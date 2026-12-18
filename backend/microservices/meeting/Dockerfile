# =====================================================================
#  Atelier Docker - microservice Meeting (Node.js / Express)
#
#  Construire l'image : docker build -t awd-meeting .
#  Lancer un conteneur : docker run -p 8083:8083 --name meetingContainer awd-meeting
#  (Pas de jar ici : l'image installe les dependances npm puis lance src/server.js.)
# =====================================================================
FROM node:22-alpine

WORKDIR /app

# Dependances d'abord : Docker garde cette couche en cache tant que package*.json ne change pas
COPY package.json package-lock.json ./
RUN npm ci --omit=dev

# Code de l'application
COPY src ./src

ENV PORT=8083
EXPOSE 8083

CMD ["node", "src/server.js"]
