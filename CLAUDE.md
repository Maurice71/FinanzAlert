# CLAUDE.md - FinanzAlert

Dieses Dokument richtet sich an Claude Code (oder jede andere KI-gestuetzte
Weiterentwicklung) innerhalb dieses Repos. Es haelt die Guardrails fest, die
bei JEDER Aenderung gelten.

## Projekt in einem Satz
Ein Java/Spring-Boot-Backend scannt boersentaeglich Marktdaten + News, laesst
Gemini ein BUY/SELL/HOLD-Signal generieren und verschickt actionable Signale
als Telegram-Push - als generische Information, nicht als Anlageberatung.

## Nicht verhandelbare Guardrails

1. **Rechtliche Positionierung (ADR-0001)**: Jede Formulierung in Prompts oder
   Benachrichtigungstexten muss deskriptiv/analytisch bleiben, niemals
   imperativ ("Jetzt kaufen!"). Der Disclaimer in der Telegram-Nachricht darf
   nicht entfernt werden.
2. **Hexagonale Modulgrenzen (ADR-0005)**: `app-domain` darf NIEMALS einen
   Import von `org.springframework.*`, `jakarta.persistence.*` oder
   `com.fasterxml.jackson.*` enthalten. Ein Verstoss ist ein Architekturbruch.
3. **Kein Lombok**: explizite Konstruktoren ueberall - Lombok wurde bewusst
   entfernt (IDE-Reibung, siehe learnings.md) und darf nicht wieder eingefuehrt
   werden.
4. **PostgreSQL speichert nur Agent-Zustand**, keine Marktdaten (keine
   Candle-/Quote-Caches in der DB) - Marktdaten werden live abgerufen.
5. **Fail-safe, nicht fail-silent**: jeder Adapter-Call im Scan-Loop ist
   einzeln try/catch-abgesichert (siehe `DailyMarketScanService.execute()`).
   Ein fehlerhaftes Symbol darf den Gesamtlauf niemals abbrechen.

## Tech-Stack

| Schicht | Technologie |
|---|---|
| Backend | Java 21, Spring Boot 3.3.4, Maven Multi-Module |
| Datenbank | PostgreSQL 16 (Docker, Port 5433), Flyway |
| Frontend | Angular 18 (Standalone Components), lightweight-charts |
| Marktdaten | Twelve Data (ADR-0002) |
| Discovery | Alpha Vantage TOP_GAINERS_LOSERS (ADR-0002) |
| News | Marketaux |
| LLM | Google Gemini `gemini-3.1-flash-lite` (ADR-0003) |
| Benachrichtigung | Telegram Bot API (ADR-0004) |

Referenz: siehe `docs/adr/` fuer die vollstaendige Begruendung jeder Wahl.

## Aktueller Stand
Alle 8 Ports (`MarketDataProvider`, `DiscoveryProvider`, `NewsProvider`,
`SignalAnalyzer`, `NotificationSender`, `WatchlistRepository`,
`ThresholdRepository`, `ScanRunRepository`) plus `TradingSignalRepository`
haben reale Adapter-Implementierungen. Keine Stubs mehr vorhanden.
`MajorIndexFilter` (S&P 500 + NASDAQ-100) ist die alleinige Filterlogik fuer
Discovery-Kandidaten in `DailyMarketScanService.buildSymbolPool()`.

## Konventionen fuer neue Klassen
- Records fuer alles Unveraenderliche (Value Objects, DTOs, Domain-Entities).
- Validierung in kompakten Konstruktoren (Value Objects) bzw. Jakarta-
  Validation-Annotationen (API-DTOs).
- Ein Interface (Port) pro faehigkeit, genau ein Adapter pro Port.
- Deutsche Log- und Exception-Messages, englische Fachbegriffe/Variablennamen.

## Bitte NICHT ohne Rueckfrage tun
- Kein echtes Order-Routing/Trade-Execution implementieren.
- Nicht zurueck zu WhatsApp als Benachrichtigungskanal wechseln.
- Keine Modultrennung aufheben (kein Code aus app-infrastructure nach
  app-domain/app-application verschieben, um "es schneller zu machen").
- Keine Marktdaten in PostgreSQL persistieren.
- Keinen echten API-Key/Token in eine versionierte Datei schreiben (nur in
  `.env`, welches gitignored ist - siehe `.env.example` fuer Platzhalter).
