# ADR-0003: LLM-Provider fuer Signal-Analyse

## Status
Akzeptiert

## Kontext
Die eigentliche BUY/SELL/HOLD-Einschaetzung soll von einem LLM auf Basis der
konkret abgerufenen Markt- und Newsdaten getroffen werden (Grounding, siehe
ADR-0001 zur sprachlichen Formulierung).

## Entscheidung
Google Gemini wird per rohem REST-Call angebunden (bewusst **ohne** Spring AI,
um volle Kontrolle ueber `responseMimeType: application/json` und das exakte
Antwortschema zu behalten). Aktuelles Modell: `gemini-3.1-flash-lite`
(konfigurierbar via `GEMINI_MODEL`).

Grounding-Strategie: Der Prompt enthaelt AUSSCHLIESSLICH konkret abgerufene
Datenpunkte (Quote, letzte 30 Tage Candles, aktuelle News mit Sentiment-Score)
und instruiert das Modell explizit, kein externes/trainiertes Wissen ueber das
Unternehmen zu verwenden, um Halluzination zu reduzieren.

## Alternativen
- `gemini-2.0-flash`: wurde vom Anbieter deprecated.
- `gemini-3.6-flash`: hat ein hartes Limit von 20 Requests/Tag im Free-Tier -
  fuer taeglich mehrere Symbol-Analysen ungeeignet.
- OpenAI GPT-4o-mini: kein kostenloses Tier verfuegbar, daher verworfen
  (Projekt soll in Free-Tier-Umgebungen betreibbar bleiben).

## Konsequenzen
- `GeminiSignalAnalyzer` ist fail-safe: jeder Fehler (Timeout, Rate-Limit,
  Parsing) fuehrt zu einem neutralen HOLD-Signal mit der Fehlermeldung als
  `reasoning`, niemals zu einer propagierten Exception.
- Bei erneuten Modell-Deprecations ist nur `GEMINI_MODEL` anzupassen, keine
  Code-Aenderung noetig.
