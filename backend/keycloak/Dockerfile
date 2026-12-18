# =====================================================================
#  Keycloak avec le realm Job_Board_Realm integre a l'image (atelier docker-compose, etape 3).
#  realm/Job_Board_Realm-realm.json est l'export du realm : clients candidat-service et gateway,
#  roles user/admin, utilisateurs ahmed (admin) et amine (user).
#  Integrer l'export dans l'image (au lieu d'un volume ./realm:...) permet de retrouver le meme
#  realm sur KillerCoda, ou seules les images de Docker Hub sont disponibles.
# =====================================================================
FROM quay.io/keycloak/keycloak:26.8.2

# Au demarrage, --import-realm importe chaque fichier JSON de ce dossier (ignore si le realm existe)
COPY realm/ /opt/keycloak/data/import/

EXPOSE 8080

# L'image de base a deja ENTRYPOINT ["/opt/keycloak/bin/kc.sh"] : on ne donne que les arguments
CMD ["start-dev", "--import-realm"]
