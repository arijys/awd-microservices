# =====================================================================
#  Atelier Docker - microservice Candidature (Spring Boot, Java 17)
#
#  1) Generer le jar (dans ce dossier) : mvn clean install
#     -> cree target/canditature-0.0.1-SNAPSHOT.jar
#  2) Construire l'image              : docker build -t awd-candidature .
#  3) Lancer un conteneur             : docker run -p 8086:8086 --name candidatureContainer awd-candidature
# =====================================================================

# FROM : image de base. Java 17 comme dans l'enonce (eclipse-temurin:17), en version JRE :
# le JDK (compilateur) est inutile pour executer un jar et l'image est 2 fois plus legere.
FROM eclipse-temurin:17-jre

# EXPOSE : port sur lequel l'application ecoute dans le conteneur (server.port = 8086)
EXPOSE 8086

# ADD : source (jar genere par Maven) -> destination dans l'image
ADD target/canditature-0.0.1-SNAPSHOT.jar app.jar

# ENTRYPOINT : commande lancee au demarrage du conteneur.
# -Xmx256m limite la memoire : tous les conteneurs du projet doivent tenir ensemble sur KillerCoda.
ENTRYPOINT ["java", "-Xmx256m", "-jar", "/app.jar"]
