# ADR-0005: Hexagonale Architektur (Ports & Adapters)

## Status
Akzeptiert

## Kontext
Das Projekt soll als Lernvehikel fuer fortgeschrittene Architekturmuster
dienen und gleichzeitig wartbar und testbar bleiben, auch wenn einzelne
externe APIs (Marktdaten, News, LLM) ausgetauscht werden muessen (siehe
ADR-0002-Nachtrag: Finnhub -> Twelve Data als praktisches Beispiel).

## Entscheidung
Vier-Module-Struktur mit harter, durch Maven erzwungener Abhaengigkeitsgrenze:

- **app-domain**: reine Java-Records (Value Objects, Entities). KEINE
  Spring-/JPA-/Jackson-Abhaengigkeit - als Compile-Time-Garantie ueber die
  pom.xml durchgesetzt.
- **app-application**: Use-Cases (`DailyMarketScanService`) und Ports
  (`port.in`/`port.out`). Nur SLF4J als technische Abhaengigkeit.
- **app-infrastructure**: alle Adapter-Implementierungen (Twelve Data, Alpha
  Vantage, Marketaux, Gemini, Telegram, JPA-Repositories).
- **app-api**: ausfuehrbare Spring-Boot-Anwendung, REST-Controller,
  Bean-Verdrahtung.

Grundsatz: **genau ein Adapter pro Port** (Spring-Bean-Eindeutigkeit wird
dadurch automatisch erzwungen - zwei konkurrierende Beans fuer denselben Port
fuehren zu einem Startup-Fehler, was Architekturverstoesse frueh sichtbar macht).

Kein Lombok: durchgaengig explizite Konstruktoren, da Lombok in der
IntelliJ-Annotation-Processing-Pipette des Nutzers wiederholt Reibung erzeugt
hat (siehe learnings.md).

## Alternativen
- **Einzelnes Spring-Boot-Modul mit Package-Konvention**: verworfen, da
  Package-Grenzen nicht durch den Compiler erzwungen werden und leicht
  erodieren.
- **Lombok fuer Boilerplate-Reduktion**: verworfen (siehe oben).

## Konsequenzen
- Neue externe Integrationen folgen immer demselben Muster: Port in
  app-application definieren, Adapter in app-infrastructure implementieren,
  ggf. Bean-Verdrahtung in app-api ergaenzen.
- `app-domain` darf **niemals** einen Spring-Import bekommen - ein Verstoss
  hiergegen ist ein Architekturbruch und muss vor dem Merge korrigiert werden.
