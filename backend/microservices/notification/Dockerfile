# =====================================================================
#  Atelier Docker - microservice Notification (Python / FastAPI)
#
#  Construire l'image : docker build -t awd-notification .
#  Lancer un conteneur : docker run -p 8084:8084 --name notificationContainer awd-notification
#  (Pas de jar ici : l'image installe requirements.txt puis lance uvicorn.)
# =====================================================================
FROM python:3.12-slim

WORKDIR /app

# Dependances d'abord : couche mise en cache tant que requirements.txt ne change pas
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

# Code de l'application
COPY app ./app

ENV PORT=8084
EXPOSE 8084

# 0.0.0.0 : ecouter sur toutes les interfaces du conteneur (127.0.0.1 serait injoignable de l'exterieur)
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8084"]
