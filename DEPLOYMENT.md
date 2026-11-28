# Running ScholarSphere with Docker

Needs Docker with Compose v2, about 4 GB RAM and 8 GB free disk (building all images).

1. Run `cp .env.example .env` and fill in the values.
2. Run `docker compose up -d --build`. The first start takes several minutes.
3. Open http://localhost:8080 and sign in with `ADMIN_EMAIL` / `ADMIN_PASSWORD`.

| Task | Command |
|---|---|
| Status | `docker compose ps` |
| Logs | `docker compose logs -f auth-service` |
| Update | `git pull && docker compose up -d --build` |
| Stop, keep data | `docker compose down` |
| Back up database | `docker compose exec -T postgres pg_dump -U scholarsphere scholarsphere_db > backup.sql` |

`docker compose down -v` also **deletes the database**.

Changing `DB_PASSWORD` or `ADMIN_PASSWORD` in `.env` does not change credentials already stored in an existing database.

## On a server with HTTPS

Keep `WEB_BIND=127.0.0.1`, and put nginx on the host in front of it:

```nginx
server {
    listen 80;
    server_name your-domain.example;
    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
    }
}
```

Then run `sudo certbot --nginx -d your-domain.example`. Open only ports 80, 443 and 22 in the firewall.

## Security

The JWT key, database password and default admin password in `application.properties` are public in Git. They are for local development only; the Docker setup overrides them all from `.env`.
