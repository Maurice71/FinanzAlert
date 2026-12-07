# FinanzAlert - Projektgrundlage

## Ziel
Ein cloudnativer, automatisierter AI Finance Agent, der boersentaeglich
Marktdaten und Finanznachrichten aggregiert, per LLM analysiert und bei
auffaelligen Kursbewegungen BUY/SELL/HOLD-Signale als Telegram-Push-
Benachrichtigung liefert. Solo-Lernprojekt mit Anspruch an Enterprise-
Architekturmuster (Hexagonal Architecture, siehe ADR-0005).

## Architekturprinzipien
1. **Hexagonal Architecture**: harte Modulgrenzen, app-domain framework-frei.
2. **Fail-safe, nicht fail-silent**: jeder externe Call ist einzeln
   try/catch-abgesichert; ein fehlerhaftes Symbol bricht nie den Gesamtlauf ab.
3. **Idempotenz**: ein Scan-Lauf pro Boersentag, geschuetzt durch `ScanRun`.
4. **Generische Information statt Anlageberatung** (ADR-0001).
5. **Free-Tier-faehig**: alle genutzten APIs und die Infrastruktur sind so
   gewaehlt, dass das MVP ohne Kosten betrieben werden kann.

## 4-Wochen-Roadmap (urspruenglicher Plan)

| Woche | Fokus | Definition of Done |
|---|---|---|
| 1 | Domain- und Application-Modul, Architekturgrundgeruest | app-domain/app-application kompilieren isoliert, erste Unit-Tests gruen |
| 2 | Infrastructure-Adapter (Marktdaten, News, Persistence) | Alle Ports haben einen echten Adapter, keine Stubs mehr |
| 3 | LLM-Analyse + Telegram-Benachrichtigung | Ende-zu-Ende-Lauf liefert eine echte Telegram-Nachricht |
| 4 | Angular-Frontend, Scheduler-Anbindung, Haertung | Frontend zeigt Kursdaten/Watchlist/Signale, Scan laeuft automatisiert |

## Dokumentationsstrategie
- Architekturentscheidungen werden als ADR unter `docs/adr/` festgehalten
  (Status/Kontext/Entscheidung/Alternativen/Konsequenzen).
- `CLAUDE.md` im Repo-Root haelt die Guardrails fest, die bei jeder
  KI-gestuetzten Weiterentwicklung gelten.

## ADR-Vorlage
```markdown
# ADR-XXXX: <Titel>

## Status
<Vorgeschlagen|Akzeptiert|Ueberholt durch ADR-YYYY>

## Kontext
<Welches Problem wird geloest?>

## Entscheidung
<Was wurde entschieden?>

## Alternativen
<Welche Optionen wurden verworfen und warum?>

## Konsequenzen
<Was folgt daraus fuer zukuenftige Entwicklung?>
```
