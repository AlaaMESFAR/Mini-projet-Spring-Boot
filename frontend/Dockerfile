# Stage 1: build the Angular files with Node
FROM node:24.22.2-alpine AS build
WORKDIR /app
# The libraries are downloaded again only when these two files change
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

# Stage 2: only nginx and the built files
FROM nginx:1.30.9-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/gestion-stages/browser /usr/share/nginx/html
EXPOSE 80
