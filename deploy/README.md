# Docker Compose deployment

This folder is the EC2 runtime template.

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
