# CocktailHub

CocktailHub ist ein Fullstack-Projekt fuer eine Cocktail- und Mocktail-Plattform. Das Repository ist als Monorepo mit Spring Boot Backend, Angular Frontend und Docker Compose vorbereitet.

## Stack

- Java 21
- Spring Boot 3
- Spring Security
- JWT Authentication
- PostgreSQL
- Flyway
- Angular
- Docker Compose

## Struktur

- `backend/` Spring-Boot-API mit Auth, Rezepten, Favoriten und Bewertungen
- `frontend/` Angular-App mit Startseite, Auth-Ansicht und Rezeptuebersicht
- `docker-compose.yml` Lokale Entwicklungsumgebung mit Postgres, Backend und Frontend

## Backend Features

- Registrierung und Login mit BCrypt und JWT
- Rollenmodell mit `USER` und `ADMIN`
- CRUD-Endpunkte fuer Rezepte
- Zutaten mit Mengen und Einheiten
- Kategorien fuer Cocktail- und Geschmacksprofile
- Suche nach Name, Zutat und Kategorie
- Favoritenfunktion
- Bewertungen mit 1 bis 5 Sternen und Kommentar

## Schnellstart

### Variante 1: Docker Compose

```bash
docker compose up --build
```

Danach sind die Services erreichbar unter:

- Frontend: `http://localhost:4200`
- Backend: `http://localhost:8080`
- PostgreSQL: `localhost:5432`

### Variante 2: Lokal entwickeln

Backend starten:

```bash
cd backend
mvn spring-boot:run
```

Frontend starten:

```bash
cd frontend
npm install
npm start
```

## Wichtige API-Endpunkte

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/recipes`
- `GET /api/recipes/{id}`
- `POST /api/recipes`
- `PUT /api/recipes/{id}`
- `DELETE /api/recipes/{id}`
- `POST /api/recipes/{id}/favorite`
- `POST /api/recipes/{id}/ratings`

## Standard-Admin

Beim ersten Start wird automatisch ein Admin-Account angelegt:

- E-Mail: `admin@cocktailhub.dev`
- Passwort: `Admin1234!`

Dieser Account kann globale Rezepte anlegen. Normale Benutzer legen lokale, eigene Rezepte an.

## Sichtbarkeit von Rezepten

- `Global`: vom Admin erstellt, fuer alle sichtbar
- `Oeffentlich`: von jedem Benutzer erstellbar, fuer alle sichtbar und bewertbar
- `Privat`: nur fuer den jeweiligen Besitzer sichtbar

## Dinge die ich noch nicht eingebunden sind

- Angular-Formulare an die REST-API anbinden
- JWT im Frontend speichern und bei Requests mitsenden
- Admin-Funktionen und Benutzerprofil ausbauen
- Tests fuer Services und Controller ergaenzen
- Optional GitHub Actions fuer CI/CD hinzufuegen
