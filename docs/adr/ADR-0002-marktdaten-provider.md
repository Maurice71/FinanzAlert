# ADR-0002: Marktdaten-Provider

## Status
Akzeptiert (mit Nachtrag zur Migration)

## Kontext
Fuer Echtzeit-/Tageskurse sowie historische Candles wird ein kostenloser
API-Provider benoetigt, der aus einem Java-Backend heraus zuverlaessig
erreichbar ist.

## Entscheidung (urspruenglich)
Finnhub wurde initial als Marktdaten-Provider gewaehlt (grosszuegiges
Free-Tier, einfache REST-API).

## Alternativen
- **Alpha Vantage**: Free-Tier-Limits fuer Quotes sehr knapp (5 Requests/Minute),
  aber TOP_GAINERS_LOSERS-Endpoint kostenlos nutzbar -> stattdessen fuer
  Discovery eingesetzt.
- **Twelve Data**: siehe Nachtrag.

## Konsequenzen (urspruenglich)
Direkte Kopplung an Finnhub ueber den `MarketDataProvider`-Port, sodass ein
Wechsel ohne Aenderung der Anwendungsschicht moeglich bleibt.

---

## Nachtrag (2026-08-20): Migration zu Twelve Data

### Kontext
Finnhub lieferte ab einem bestimmten Zeitpunkt durchgaengig `403 Forbidden`
fuer serverseitige Requests, waehrend identische Requests im Browser
zuverlaessig `200 OK` mit validen Daten lieferten (API-Key/Account also
nachweislich gueltig).

### Durchgefuehrte Diagnose
1. Rate-Limit-Theorie: Throttling ergaenzt, Key regeneriert -> weiterhin 403.
2. User-Agent-Header ergaenzt -> keine Aenderung.
3. Vollstaendiger realistischer Browser-Header-Satz (Accept, Accept-Language,
   Accept-Encoding, Connection, Sec-Fetch-*) -> Accept-Encoding brach die
   automatische gzip-Dekompression von Apache HttpClient5 (neues Symptom:
   JSON-Parse-Fehler statt 403) -> Header wieder entfernt, 403 blieb.
4. Wechsel von Javas Default-HttpClient zu Apache HttpClient5 -> keine
   Aenderung.
5. IPv4 erzwungen (`java.net.preferIPv4Stack=true`) -> keine Aenderung.
6. Temporaerer `DiagnosticController` gebaut, der ueber denselben RestClient-
   Bean `api.ipify.org` aufrief und die zurueckgelieferte IP mit Browser- und
   `curl.exe`-IP verglich -> **alle drei IPs identisch**, IP-/Proxy-/VPN-
   Erklaerung damit ausgeschlossen.

### Entscheidung
Finnhub (bzw. eine vorgelagerte Cloudflare-Schicht) blockiert vermutlich ueber
eine JavaScript-basierte Bot-Challenge, die kein serverseitiger HTTP-Client in
irgendeiner Sprache loesen kann, ohne eine echte JS-Runtime (z. B. einen
Headless-Browser) einzusetzen - fuer dieses Projekt unverhaeltnismaessig.
Finnhub wurde vollstaendig durch **Twelve Data** ersetzt (Free-Tier mit
nutzbaren Quote-/Time-Series-Endpoints, im Gegensatz zu Alpha Vantages
Premium-only `market_movers`-Endpoint). Der temporaere `DiagnosticController`
wurde nach Abschluss der Diagnose wieder entfernt.

### Konsequenz
Twelve Data Free-Tier erfordert striktes Throttling (8 Credits/Minute = 8s
Pause zwischen Symbol-Calls, zusaetzliche Pause vor dem teureren
`time_series`-Call) - umgesetzt in `DailyMarketScanService`.
