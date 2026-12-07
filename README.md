# FinanzAlert

![CI](https://github.com/Maurice71/FinanzAlert/actions/workflows/ci.yml/badge.svg)

Ein cloudnativer, automatisierter AI Finance Agent: boersentaeglicher Scan von
Marktdaten und Finanznachrichten, LLM-gestuetzte BUY/SELL/HOLD-Analyse und
Zustellung actionabler Signale per Telegram-Push. Siehe `docs/adr/` fuer die
Begruendung jeder Architektur- und Technologieentscheidung und `CLAUDE.md`
fuer die Entwicklungs-Guardrails.

> **Hinweis:** FinanzAlert liefert generische, informatorische Marktanalysen,
> keine personalisierte Anlageberatung. Siehe [ADR-0001](docs/adr/ADR-0001-rechtliche-positionierung.md).

## Architektur

```
                         ┌─────────────────────┐
                         │   Angular Frontend   │
                         │  (Market-Data, Watch-│
                         │  list, Signal-History)│
                         └──────────┬───────────┘
                                    │ REST (CORS, localhost:4200)
                         ┌──────────▼───────────┐
                         │      app-api          │  Controller, Bean-Wiring
                         ├───────────────────────┤
                         │  app-infrastructure    │  Adapter: Twelve Data,
                         │                        │  Alpha Vantage, Marketaux,
                         │                        │  Gemini, Telegram, JPA
                         ├───────────────────────┤
                         │   app-application      │  Use-Cases, Ports
                         ├───────────────────────┤
                         │     app-domain         │  Value Objects, Entities
                         │  (keine Framework-     │  (zero Dependencies)
                         │   Abhaengigkeiten)     │
                         └───────────────────────┘
```

Hexagonale Architektur (Ports & Adapters), durch Maven-Modulgrenzen erzwungen.
Details: [ADR-0005](docs/adr/ADR-0005-hexagonale-architektur.md).

## Tech-Stack

| Schicht | Technologie |
|---|---|
| Backend | Java 21, Spring Boot 3.3.4, Maven Multi-Module |
| Datenbank | PostgreSQL 16 (Docker), Flyway-Migrationen |
| Frontend | Angular 18 (Standalone Components), lightweight-charts |
| Marktdaten | [Twelve Data](https://twelvedata.com) |
| Discovery (Top Gainers/Losers) | [Alpha Vantage](https://www.alphavantage.co) |
| Finanznachrichten | [Marketaux](https://www.marketaux.com) |
| LLM-Analyse | [Google Gemini](https://aistudio.google.com) (`gemini-3.1-flash-lite`) |
| Benachrichtigung | [Telegram Bot API](https://core.telegram.org/bots/api) |

## Voraussetzungen

- JDK 21
- Maven 3.9+ (oder die IDE-eigene Maven-Integration)
- Node.js 20+ und npm
- Docker (fuer PostgreSQL)

## Lokales Setup

### 1. Repository klonen und Umgebungsvariablen anlegen

```bash
git clone https://github.com/Maurice71/FinanzAlert.git finanzalert
cd finanzalert
cp .env.example .env
```

Trage in `.env` deine eigenen API-Keys ein (siehe Kommentare in
`.env.example` fuer die jeweiligen Links zur Key-Erstellung):

- **Twelve Data**: https://twelvedata.com/account/api-keys
- **Alpha Vantage**: https://www.alphavantage.co/support/#api-key
- **Marketaux**: https://www.marketaux.com/account/dashboard
- **Gemini**: https://aistudio.google.com/app/apikey
- **Telegram Bot**: Bot via [@BotFather](https://t.me/BotFather) anlegen,
  Chat-ID z. B. ueber [@userinfobot](https://t.me/userinfobot) ermitteln.

### 2. PostgreSQL starten

```bash
cd infra
docker compose up -d
```

Die Datenbank ist danach unter `localhost:5433` erreichbar (Port 5433 statt
5432, falls lokal bereits eine native Postgres-Installation laeuft).

### 3. Backend bauen und starten

```bash
cd backend
mvn clean install
mvn -pl app-api spring-boot:run
```

Die Umgebungsvariablen aus `.env` muessen dem Java-Prozess zur Verfuegung
stehen (z. B. via IntelliJ EnvFile-Plugin, `export $(cat ../.env | xargs)`
oder einem Tool wie `direnv`).

Nach dem Start:
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health-Check: http://localhost:8080/actuator/health

### 4. Frontend bauen und starten

```bash
cd frontend
npm install --legacy-peer-deps
npm start
```

Frontend laeuft danach unter http://localhost:4200.

### 5. Scan manuell ausloesen (ohne externen Scheduler)

```bash
curl -X POST http://localhost:8080/internal/jobs/daily-scan \
  -H "X-Scheduler-Token: <dein SCHEDULER_SHARED_SECRET aus .env>"
```

Fuer den produktiven, boersentaeglichen Betrieb kann dieser Endpunkt von einem
externen Cron-Dienst (z. B. [cron-job.org](https://cron-job.org), ein GitHub
Actions Scheduled Workflow oder der Free-Tier-Scheduler eines Cloud-Anbieters)
aufgerufen werden.

## Projektstruktur

```
finanzalert/
├── backend/
│   ├── app-domain/          # Value Objects, Entities - framework-frei
│   ├── app-application/     # Use-Cases, Ports (in/out)
│   ├── app-infrastructure/  # Adapter: APIs, Persistence
│   └── app-api/             # Spring-Boot-Anwendung, REST-Controller
├── frontend/                 # Angular SPA
├── infra/
│   └── docker-compose.yml   # PostgreSQL
├── docs/
│   ├── adr/                  # Architecture Decision Records
│   └── PROJEKTGRUNDLAGE.md  # Urspruengliche Roadmap und Prinzipien
├── CLAUDE.md                 # Guardrails fuer KI-gestuetzte Weiterentwicklung
├── .env.example               # Platzhalter-Secrets zum Kopieren nach .env
└── .gitignore
```

## Tests und CI

- **Domain-Tests** (`app-domain`): Value Objects und Domain-Regeln, framework-frei mit JUnit 5
- **Application-Tests** (`app-application`): Filterlogik der Discovery-Kandidaten
- **Smoke-Test** (`app-api`): Spring-Kontext inkl. Flyway-Migrationen gegen eine echte PostgreSQL-Instanz via Testcontainers

```bash
cd backend
mvn verify
```

Bei jedem Push auf `main` baut eine GitHub-Actions-Pipeline Backend und Frontend
und fuehrt alle Tests aus (`.github/workflows/ci.yml`).

## Dokumentation

Alle wesentlichen Architektur- und Technologieentscheidungen sind als ADRs
dokumentiert:

- [ADR-0001: Rechtliche Positionierung](docs/adr/ADR-0001-rechtliche-positionierung.md)
- [ADR-0002: Marktdaten-Provider](docs/adr/ADR-0002-marktdaten-provider.md) (inkl. Finnhub→Twelve-Data-Migration)
- [ADR-0003: LLM-Provider](docs/adr/ADR-0003-llm-provider.md)
- [ADR-0004: Benachrichtigungskanal](docs/adr/ADR-0004-benachrichtigungskanal.md)
- [ADR-0005: Hexagonale Architektur](docs/adr/ADR-0005-hexagonale-architektur.md)

## Sicherheitshinweis

Dieses Repository enthaelt **keine echten Secrets** - `.env` ist gitignored,
`.env.example` enthaelt ausschliesslich Platzhalter. Trage niemals echte
API-Keys oder Tokens in eine versionierte Datei ein.

## Lizenz

MIT, siehe [LICENSE](LICENSE).
