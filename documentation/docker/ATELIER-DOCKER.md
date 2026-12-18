# Ateliers Docker et docker-compose : projet Job Board (AWD)

Ce document applique les deux ateliers au projet :

- **Atelier « Micro Service avec Docker »** : Dockerfile, image, conteneur local, Docker Hub, test sur KillerCoda.
- **Atelier « Application multi-conteneurs »** : `docker-compose.yml`, lancement local, realm Keycloak, push sur Docker Hub, lancement sur KillerCoda.

## Fichiers ajoutés au projet

| Fichier | Rôle |
|---|---|
| `backend/microservices/<service>/Dockerfile` | Image de chaque microservice (eureka, candidat, job, gateway, canditature, meeting, notification) |
| `backend/microservices/<service>/.dockerignore` | N'envoie au moteur Docker que ce dont l'image a besoin (le jar pour les services Java) |
| `backend/microservices/job/database/Dockerfile` | Image MySQL 8.4 qui contient `job_db.sql` (tables + 5 offres d'exemple) |
| `backend/keycloak/Dockerfile` | Image Keycloak 26.8.2 qui contient l'export du realm `Job_Board_Realm` |
| `backend/docker-compose.yml` | Application complète : build + run des 9 conteneurs |
| `backend/docker-compose.killercoda.yml` | Même fichier sans les lignes `build` : uniquement des images Docker Hub (KillerCoda) |
| `backend/.env.example` | Modèle du fichier `.env` qui donne votre identifiant Docker Hub aux noms d'images |

Aucun fichier `application.properties` n'a été modifié : le projet se lance toujours sans Docker (`mvn spring-boot:run`). En Docker, les valeurs `localhost` sont remplacées par les variables `environment` du `docker-compose.yml` (voir Atelier 2, étape 1).

---

# Atelier 1 : dockerisation d'un microservice

L'atelier est fait sur le microservice **Job** : il répond sans token. Candidat, lui, est protégé par Keycloak (atelier précédent) : seul dans un conteneur, il répondrait `401 Unauthorized` à `/api/candidates`. Les Dockerfiles des autres services suivent exactement le même modèle.

## Partie I : dockerisation en local

### a. Le Dockerfile

`backend/microservices/job/Dockerfile` :

```dockerfile
FROM eclipse-temurin:17-jre
EXPOSE 8082
ADD target/job-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-Xmx256m", "-jar", "/app.jar"]
```

- **FROM** : image de base Java 17. On prend la variante JRE de `eclipse-temurin:17` (celle de l'énoncé) : le compilateur est inutile pour exécuter un jar, et l'image est deux fois plus légère, donc plus rapide à pousser sur Docker Hub.
- **EXPOSE** : port de l'application dans le conteneur (`server.port=8082`).
- **ADD** : source (jar créé par Maven) → destination dans l'image.
- **ENTRYPOINT** : commande lancée au démarrage du conteneur. `-Xmx256m` limite la mémoire, parce que 9 conteneurs doivent tenir ensemble sur KillerCoda (atelier 2).

### b. Générer le jar

```bash
cd backend/microservices/job
mvn clean install
```

Ou dans IntelliJ : panneau Maven → job → Lifecycle → `clean`, puis `install`.
Résultat : `target/job-0.0.1-SNAPSHOT.jar`.

### c. Créer l'image

```bash
docker build -t awd-job .
```

Ou dans IntelliJ : Run → Edit Configurations → `+` → Docker → Dockerfile. Choisir `backend/microservices/job/Dockerfile`, Image tag = `awd-job`, et **décocher « Run built image »**.

Vérification : Docker Desktop → Images → Local → `awd-job`.

### d. Lancer un conteneur

```bash
docker run -d -p 8092:8082 -e EUREKA_CLIENT_ENABLED=false --name jobContainer awd-job
```

- `8092` : port sur votre machine. `8082` : port de l'application dans le conteneur.
- `jobContainer` : nom du conteneur. `awd-job` : nom de l'image créée à l'étape c.
- `-e EUREKA_CLIENT_ENABLED=false` : seul, le conteneur n'a pas de serveur Eureka. Cette variable évite des erreurs de connexion en boucle dans les logs.

Ou dans Docker Desktop : Images → `awd-job` → Run → Optional settings : Container name `jobContainer`, Host port `8092`, variable `EUREKA_CLIENT_ENABLED` = `false`.

Tests (Docker Desktop → Containers → lien `8092:8082`) :

| URL | Résultat attendu |
|---|---|
| http://localhost:8092/api/jobs | `[]` : la base H2 du conteneur est vide au démarrage |
| http://localhost:8092/swagger-ui.html | Swagger du microservice : ajouter une catégorie (POST `/api/categories`) puis un job (POST `/api/jobs`) avec « Try it out » |
| http://localhost:8092/api/jobs/1 | Le job créé |
| http://localhost:8092/actuator/health | `{"status":"UP",...}` |

Arrêt : `docker stop jobContainer`, suppression : `docker rm jobContainer`.

## Partie II : Docker Hub et KillerCoda

### i. Se connecter et tenter un push

```bash
docker login
docker push awd-job
```

Le push échoue (`denied: requested access to the resource is denied`) : l'image doit d'abord être taguée avec votre identifiant Docker Hub.

### ii. Taguer puis pousser

```bash
docker tag awd-job <username>/awd-job:1.0
docker push <username>/awd-job:1.0
```

> **Mac Apple Silicon (M1, M2, M3…)** : KillerCoda tourne en amd64. Construisez l'image pour cette architecture avant de la taguer, sinon le conteneur s'arrête sur KillerCoda avec `exec format error` :
> `docker build --platform linux/amd64 -t awd-job .`

Vérification : https://hub.docker.com → Repositories → `awd-job`, tag `1.0`.

### iii. Récupérer l'image sur KillerCoda

https://killercoda.com → Playgrounds → Ubuntu (session d'1 heure).

```bash
docker pull <username>/awd-job:1.0
docker images
```

### iv. Démarrer un conteneur cloud

```bash
docker run -d -p 8092:8082 -e EUREKA_CLIENT_ENABLED=false --name job1 <username>/awd-job:1.0
docker ps
```

Attendre 20 à 30 secondes que Spring Boot démarre (`docker logs job1` affiche `Started JobApplication`).

### v. Tester le microservice

Dans le terminal KillerCoda (`localhost` désigne ici la machine cloud) :

```bash
curl -s -X POST http://localhost:8092/api/categories -H "Content-Type: application/json" \
  -d '{"name":"DevOps","description":"Cloud, CI/CD et conteneurs"}'

curl -s -X POST http://localhost:8092/api/jobs -H "Content-Type: application/json" \
  -d '{"name":"DevOps Engineer","description":"Docker et Kubernetes","available":true,"date":"2026-12-18","categoryId":1}'

curl -s http://localhost:8092/api/jobs
curl -s http://localhost:8092/api/jobs/1
```

Puis dans le navigateur : menu en haut à droite → **Traffic / Ports** → Custom port `8092` → **Access**, et ajouter `/api/jobs`, `/api/jobs/1` ou `/swagger-ui.html` à l'adresse.

## Captures à faire (atelier 1)

1. Le Dockerfile ouvert dans IntelliJ.
2. Le jar dans `target/` après `mvn clean install`.
3. La fin de `docker build` (ou de la configuration IntelliJ) et l'image dans Docker Desktop → Images.
4. Le conteneur `jobContainer` dans Docker Desktop → Containers, et `/api/jobs` dans le navigateur.
5. L'erreur du premier `docker push`, puis le `docker tag` et le `docker push` réussis.
6. Le dépôt `awd-job` sur hub.docker.com.
7. KillerCoda : `docker pull`, `docker images`, `docker run`, `docker ps`.
8. KillerCoda : les réponses JSON des `curl`, puis `/api/jobs` ouvert via Traffic / Ports.

---

# Atelier 2 : application multi-conteneurs (docker-compose)

## Étape 1 : le fichier docker-compose.yml

`backend/docker-compose.yml` décrit 9 conteneurs dans un même réseau Docker, `jobboard-net` (celui du schéma d'architecture) :

| Service | Image | Port | Rôle |
|---|---|---|---|
| `eureka` | `awd-eureka` | 8761 | Annuaire des services |
| `keycloak` | `awd-keycloak` | 8080 | Serveur d'authentification, realm `Job_Board_Realm` importé au démarrage |
| `mysql` | `awd-job-mysql` | 3307 → 3306 | Base `job_db` du microservice Job |
| `job` | `awd-job` | 8082 | Offres et catégories (profil `mysql`) |
| `candidat` | `awd-candidat` | 8081 | Candidats et adresses (H2), appelle Job avec OpenFeign |
| `candidature` | `awd-candidature` | 8086 | Candidatures |
| `meeting` | `awd-meeting` | 8083 | Entretiens (Node.js) |
| `notification` | `awd-notification` | 8084 | Notifications (Python / FastAPI) |
| `gateway` | `awd-gateway` | 8085 | Point d'entrée unique, vérifie les tokens Keycloak |

Les ports sont ceux du projet sans Docker : les collections Postman de `documentation/postman` marchent sans changement. MySQL est publié sur le port 3307 de la machine pour ne pas entrer en conflit avec un MySQL local (XAMPP, WAMP) déjà sur 3306.

Les instructions utilisées :

- **build** : dossier qui contient le Dockerfile du service.
- **image** : nom de l'image générée, `<DOCKERHUB_USER>/awd-<service>:1.0`, prêt pour Docker Hub.
- **ports** : `"machine:conteneur"`.
- **depends_on** : ordre de démarrage. Avec `condition: service_healthy`, un service attend que le **healthcheck** de sa dépendance réussisse : les microservices attendent qu'Eureka réponde, et Job attend que MySQL accepte les connexions.
- **environment** : variables qui remplacent les valeurs des `application.properties`.
- **platform: linux/amd64** : images toujours construites pour l'architecture de KillerCoda, même depuis un Mac Apple Silicon.
- **volumes** : les données MySQL survivent à `docker compose down` (mais pas à `docker compose down -v`).
- **restart** : redémarre un conteneur qui s'arrête sur une erreur.

### localhost dans un conteneur

Dans un conteneur, `localhost` désigne le conteneur lui-même. Un service en appelle donc un autre par son **nom de service** : `http://eureka:8761`, `http://keycloak:8080`, `mysql:3306`, `http://job:8082`. L'énoncé demande de remplacer `localhost` dans `application.properties`. Ici on obtient le même résultat avec des variables d'environnement, que Spring Boot fait passer avant le fichier. Le projet continue donc de fonctionner sans Docker.

| Variable (docker-compose) | Propriété remplacée | Services |
|---|---|---|
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka:8761/eureka` | `eureka.client.service-url.defaultZone` | job, candidat, candidature, gateway |
| `EUREKA_HOST=eureka` | lu par `src/eureka.js` | meeting |
| `EUREKA_SERVER=http://eureka:8761/eureka/` | lu par `app/eureka.py` | notification |
| `JOB_SERVICE_URL=http://job:8082` | `job.service.url` (OpenFeign) | candidat |
| `SPRING_PROFILES_ACTIVE=mysql` et `SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/job_db...` | profil et base de Job | job |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI=http://keycloak:8080/...` | clés publiques de Keycloak | candidat, gateway |

**Cas de Keycloak.** Les tokens sont demandés depuis votre machine (Postman) sur `http://localhost:8080` : leur émetteur (claim `iss`) vaut `http://localhost:8080/realms/Job_Board_Realm`. L'`issuer-uri` reste donc `localhost:8080`, mais les clés publiques sont téléchargées par le conteneur, donc via `http://keycloak:8080` (`jwk-set-uri`). C'est la même technique que dans le fichier de l'énoncé (`ISSUER_URI` sur localhost, `JWK_SET_URI` sur keycloak).

## Étape 2 : lancer l'application multi-conteneurs

Arrêter d'abord ce qui occupe déjà les ports : les services lancés avec IntelliJ ou `mvn spring-boot:run`, un Keycloak local, et le conteneur Keycloak de l'atelier précédent (`docker compose -f backend/keycloak/docker-compose.yml down`).

```bash
# 1. Les 5 jars Java en une commande (pom agrégateur)
cd backend/microservices
mvn clean install -DskipTests

# 2. Construire les images et démarrer les 9 conteneurs
cd ..
docker compose up -d --build
docker compose ps
```

Si `docker compose` n'est pas reconnu, utiliser `docker-compose up -d --build`. Le premier lancement télécharge les images de base et prend quelques minutes. Ensuite, compter 1 à 2 minutes pour que tous les services démarrent et s'enregistrent dans Eureka.

Vérifications :

| URL | Résultat attendu |
|---|---|
| http://localhost:8761 | Eureka : CANDIDAT, CANDIDATURE, GATEWAY, JOB, MEETING, NOTIFICATION en UP |
| http://localhost:8082/api/jobs | Les 5 offres de `job_db.sql`, lues dans le conteneur MySQL |
| http://localhost:8085/swagger-ui.html | Portail Swagger unifié de la Gateway |
| http://localhost:8085/actuator/gateway/routes | Les routes `lb://...` de la Gateway |
| http://localhost:8080/admin | Console Keycloak (admin / admin) |

Appels via la Gateway, avec un token (collection Postman `Atelier-Keycloak`, ou en ligne de commande depuis Git Bash, macOS ou Linux) :

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/realms/Job_Board_Realm/protocol/openid-connect/token \
  -d grant_type=password -d client_id=candidat-service -d client_secret=candidat-service-secret \
  -d username=ahmed -d password=ahmed123 | sed -E 's/.*"access_token":"([^"]+)".*/\1/')

curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8085/jobs/api/jobs
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8085/candidat/api/candidates/jobs
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8085/meeting/api/meetings/hello
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8085/notification/api/notifications/hello
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8085/candidature/mic3/candidature/hello
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8085/jobs/api/jobs   # sans token : 401
```

`/candidat/api/candidates/jobs` traverse trois conteneurs : Gateway → Candidat → Job (OpenFeign sur `http://job:8082`) → MySQL.

Commandes utiles : `docker compose logs -f gateway`, `docker compose restart candidat`, `docker compose down` (arrêt), `docker compose down -v` (arrêt et base MySQL remise à zéro).

## Étape 3 : le realm Keycloak dans le Keycloak de Docker

L'énoncé fait exporter le realm, puis l'importer à la main dans le Keycloak de Docker. Dans ce projet, l'export existe déjà (`backend/keycloak/realm/Job_Board_Realm-realm.json`) et il est **intégré à l'image** `awd-keycloak`. Keycloak l'importe tout seul au démarrage du conteneur (`start-dev --import-realm`), en local comme sur KillerCoda.

Vérification : http://localhost:8080/admin (admin / admin) → realm **Job_Board_Realm** → Clients (`candidat-service`, `gateway`) et Users (`ahmed` / `ahmed123` rôle admin, `amine` / `amine123` rôle user).

Si vous avez modifié le realm dans votre Keycloak local, réexportez-le, Keycloak **arrêté** (fermer la fenêtre ou Ctrl + C), depuis le dossier `bin` de Keycloak :

```bash
kc.bat export --realm Job_Board_Realm --file Job_Board_Realm-realm.json --users realm_file    # Windows
./kc.sh export --realm Job_Board_Realm --file Job_Board_Realm-realm.json --users realm_file   # macOS / Linux
```

Remplacez `backend/keycloak/realm/Job_Board_Realm-realm.json` par le nouveau fichier, puis `docker compose up -d --build keycloak`.

L'import manuel de l'énoncé reste possible : console → liste des realms → **Create realm** → **Browse** → choisir le fichier JSON → garder le nom `Job_Board_Realm` → Create.

## Étape 4 : Docker Hub et KillerCoda

### Pousser les 9 images

```bash
cd backend
cp .env.example .env          # puis remplacer votre-username par votre identifiant Docker Hub
docker login
docker compose build
docker compose push
```

Le push est long la première fois (9 images, dont Keycloak et MySQL). Vérification : hub.docker.com → 9 dépôts `awd-*` avec le tag `1.0`.

### Lancer toutes les instances sur KillerCoda

1. https://killercoda.com → Playgrounds → Ubuntu.
2. Créer le fichier et y coller le contenu de **`backend/docker-compose.killercoda.yml`**. C'est le `docker-compose.yml` sans les lignes `build` : sur KillerCoda il n'y a ni code source ni image locale, seulement les images de Docker Hub.
   ```bash
   cat > docker-compose.yml
   ```
   Coller (Ctrl + Shift + V), puis terminer par Ctrl + D. Ou bien : `vi docker-compose.yml`, touche `i`, coller, Échap, `:wq`.
3. Vérifier : `cat docker-compose.yml`.
4. Lancer :
   ```bash
   export DOCKERHUB_USER=<username>
   docker compose up -d          # ou : docker-compose up -d
   docker ps
   ```
   Les images sont téléchargées depuis Docker Hub, puis les conteneurs démarrent. Relancer `docker ps` jusqu'à voir les 9 conteneurs « Up » (eureka et mysql « healthy »).
5. Tester dans le terminal (`localhost` = la machine KillerCoda) :
   ```bash
   curl -s http://localhost:8761/eureka/apps | grep '<name>'
   curl -s http://localhost:8082/api/jobs
   ```
   Puis les commandes `TOKEN=...` et `curl ... http://localhost:8085/...` de l'étape 2, telles quelles.
6. Dans le navigateur : menu en haut à droite → **Traffic / Ports** → Custom port :
   - `8761` → Access : page Eureka avec les services enregistrés dans le cloud.
   - `8085` → ajouter `/swagger-ui.html` : portail Swagger de la Gateway.
   - `8082` → ajouter `/api/jobs` : les offres lues dans MySQL.

> Le token doit être demandé dans le terminal KillerCoda, sur `http://localhost:8080`. Un token obtenu via l'adresse publique Traffic / Ports a un autre émetteur (`iss`) : la Gateway le refuse (401).

## Captures à faire (atelier 2)

1. Le fichier `docker-compose.yml` dans IntelliJ.
2. La fin de `docker compose up -d --build` (9 conteneurs créés et démarrés) et `docker compose ps`.
3. Docker Desktop → Containers : le groupe `awd-jobboard` avec les 9 conteneurs, et Images.
4. Eureka (http://localhost:8761) avec tous les services en UP.
5. `/api/jobs` (5 offres MySQL) et des appels via la Gateway avec token (Postman ou curl), plus un 401 sans token.
6. La console Keycloak de Docker avec le realm `Job_Board_Realm`, ses clients et ses utilisateurs.
7. `docker compose build` et `docker compose push`, puis les 9 dépôts sur hub.docker.com.
8. KillerCoda : `cat docker-compose.yml`, `docker compose up -d`, `docker ps`.
9. KillerCoda : Eureka via Traffic / Ports (port 8761) avec les services enregistrés, et un service testé (8085 ou 8082).

---

# Dépannage

| Symptôme | Cause et solution |
|---|---|
| `ADD failed` ou `target/...jar: not found` au build | Le jar n'existe pas : `mvn clean install` (atelier 1) ou `mvn clean install -DskipTests` dans `backend/microservices` (atelier 2) |
| `port is already allocated` | Un autre programme utilise le port : arrêter les services lancés dans IntelliJ, le Keycloak local ou le conteneur `keycloak-awd` de l'atelier précédent |
| `exec format error` sur KillerCoda | Image construite sur un Mac Apple Silicon sans `--platform linux/amd64` (atelier 1). Le docker-compose le fait déjà avec `platform: linux/amd64` : reconstruire puis repousser |
| `pull access denied for votre-username/...` | `DOCKERHUB_USER` n'est pas défini : fichier `.env` en local, `export DOCKERHUB_USER=...` sur KillerCoda |
| `required variable DOCKERHUB_USER is missing` | Même cause, sur KillerCoda : faire l'`export` avant `docker compose up -d` |
| Un service manque dans Eureka | Attendre 30 secondes (heartbeat), puis `docker compose logs <service>` |
| Job redémarre, `Communications link failure` | MySQL n'était pas prêt : le healthcheck le gère normalement. Voir `docker compose logs mysql` |
| 401 via la Gateway avec un token | Token expiré (30 min) ou demandé sur une autre adresse que `http://localhost:8080` |
| Le realm n'apparaît pas | `docker compose logs keycloak \| grep -i import` : les lignes d'import du fichier `Job_Board_Realm-realm.json` doivent apparaître |
| KillerCoda lent ou conteneurs arrêtés | `docker stats` pour la mémoire. Relancer un conteneur : `docker compose up -d <service>` |
