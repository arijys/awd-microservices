# =====================================================================
#  Atelier Docker - microservice Job (Spring Boot, Java 17)
#
#  1) Generer le jar (dans ce dossier) : mvn clean install
#     -> cree target/job-0.0.1-SNAPSHOT.jar
#  2) Construire l'image              : docker build -t awd-job .
#  3) Lancer un conteneur             : docker run -p 8082:8082 --name jobContainer awd-job
# =====================================================================

# FROM : image de base. Java 17 comme dans l'enonce (eclipse-temurin:17), en version JRE :
# le JDK (compilateur) est inutile pour executer un jar et l'image est 2 fois plus legere.
FROM eclipse-temurin:17-jre

# EXPOSE : port sur lequel l'application ecoute dans le conteneur (server.port = 8082)
EXPOSE 8082

# ADD : source (jar genere par Maven) -> destination dans l'image
ADD target/job-0.0.1-SNAPSHOT.jar app.jar

# ENTRYPOINT : commande lancee au demarrage du conteneur.
# -Xmx256m limite la memoire : tous les conteneurs du projet doivent tenir ensemble sur KillerCoda.
ENTRYPOINT ["java", "-Xmx256m", "-jar", "/app.jar"]
