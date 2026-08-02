# Docker Compose deployment

This folder is the EC2 runtime template.

## Run frontend, backend, and MySQL together

Use this version when one server runs everything with Docker Compose.

```bash
cp .env.local.example .env.local
vi .env.local
docker compose --env-file .env.local -f docker-compose.local.yml pull
docker compose --env-file .env.local -f docker-compose.local.yml up -d
```

Open the frontend:

```text
http://localhost:3000
```

On EC2, use the EC2 public IP or domain instead of `localhost`.

Check logs:

```bash
docker compose --env-file .env.local -f docker-compose.local.yml logs -f
```

Stop containers:

```bash
docker compose --env-file .env.local -f docker-compose.local.yml down
```

Reset containers and MySQL data:

```bash
docker compose --env-file .env.local -f docker-compose.local.yml down -v
```

## Run with an external database

Use `docker-compose.yml` when MySQL is outside Docker, for example AWS RDS.

## Files on EC2

Place these files under:

```text
/opt/handmade-qr
```

Required files:

```text
docker-compose.yml
.env
```

Create `.env` from `.env.example` and fill real values.

## Start containers

```bash
cd /opt/handmade-qr
docker compose pull
docker compose up -d
```

## Check containers

```bash
docker compose ps
docker compose logs -f backend
docker compose logs -f frontend
```

## Current Jenkins scope

The current Jenkinsfiles build Docker images locally in Jenkins.

To make Jenkins push images and deploy to EC2, configure these first:

- Docker registry account, such as Docker Hub or AWS ECR
- Jenkins registry credential ID
- EC2 public IP or domain
- Jenkins SSH key credential ID
- `/opt/handmade-qr/docker-compose.yml` and `.env` on EC2
