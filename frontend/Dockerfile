# Co-Hobby web frontend image (issue #72), used by the root docker-compose.yml.
# The build calls the API on its own origin (/api/v1); nginx forwards /api to the API container.
FROM node:22-alpine AS build
WORKDIR /src
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
# The demo sign-in (no account) is off; build with --build-arg VITE_DEV_SIGN_IN=true to add it.
ARG VITE_DEV_SIGN_IN=false
ENV VITE_DEV_SIGN_IN=$VITE_DEV_SIGN_IN
RUN npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /src/dist /usr/share/nginx/html
EXPOSE 80
