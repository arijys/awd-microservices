# =====================================================================
#  Base MySQL du microservice Job, avec le script job_db.sql integre a l'image.
#  Le script est execute automatiquement au PREMIER demarrage (volume de donnees vide).
#  Integrer le script dans l'image (au lieu d'un volume ./database:...) permet de lancer
#  la base sur KillerCoda, ou seules les images de Docker Hub sont disponibles.
# =====================================================================
FROM mysql:8.4
COPY job_db.sql /docker-entrypoint-initdb.d/
EXPOSE 3306
