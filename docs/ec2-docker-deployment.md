# SplitSmart EC2 Docker Compose Deployment

This deployment profile is optimized for a low-resource AWS EC2 instance running Docker Compose.

## Recommended Instance

- Minimum for demo use: `t3.micro` with 1 GB swap enabled
- Safer choice: `t3.small`
- OS: Ubuntu 22.04 or 24.04 LTS
- Open inbound ports: `22`, `80`
- Keep backend `8080` and PostgreSQL `5432` closed publicly

## Required Environment Variables

Create a `.env` file in the repository root on the EC2 instance:

```env
POSTGRES_DB=splitsmart
POSTGRES_USER=splitsmart
POSTGRES_PASSWORD=replace-with-a-strong-database-password

SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/splitsmart
SPRING_DATASOURCE_USERNAME=splitsmart
SPRING_DATASOURCE_PASSWORD=replace-with-a-strong-database-password

APP_JWT_SECRET=replace-with-a-long-random-secret-at-least-64-characters-long
APP_CORS_ALLOWED_ORIGIN=http://your-ec2-public-ip-or-domain
APP_FRONTEND_URL=http://your-ec2-public-ip-or-domain

VITE_API_URL=/api/v1
```

`VITE_API_URL=/api/v1` makes the browser call the same host that served the frontend. Nginx proxies `/api/*` to the backend container.

## EC2 Setup

```bash
sudo apt update
sudo apt install -y docker.io docker-compose-plugin git
sudo systemctl enable --now docker
sudo usermod -aG docker ubuntu
```

Log out and back in after adding the user to the Docker group.

For `t3.micro`, add swap before building:

```bash
sudo fallocate -l 1G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab
```

## Deploy

```bash
git clone https://github.com/utdgloryhunter/split-smart.git
cd split-smart
cp .env.example .env
nano .env
docker compose up -d --build
```

Check status:

```bash
docker compose ps
docker compose logs -f backend
```

Open:

```text
http://your-ec2-public-ip
```

## Updates

```bash
git pull
docker compose up -d --build
docker image prune -f
```

## Notes

- Containers use `restart: unless-stopped`, so they restart after EC2 reboot.
- PostgreSQL is not exposed publicly.
- The frontend is exposed on port `80`.
- The backend is reachable only inside Docker. The frontend Nginx container proxies `/api/*` to the backend service.
