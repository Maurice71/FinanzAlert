# ADR-0001: Rechtliche Positionierung als generische Information

## Status
Akzeptiert

## Kontext
FinanzAlert generiert BUY/SELL/HOLD-Einschaetzungen auf Basis von Marktdaten,
Nachrichten und einer LLM-Analyse. Eine personalisierte Anlageberatung im Sinne
des WpHG (Wertpapierhandelsgesetz) bzw. MiFID II unterliegt in Deutschland/der
EU einer Erlaubnispflicht (§ 2 Abs. 2 Nr. 4 WpHG) und darf nur von zugelassenen
Instituten erbracht werden. Als Privatperson/Solo-Projekt ist eine solche
Zulassung nicht vorhanden und auch nicht das Ziel des Projekts.

## Entscheidung
FinanzAlert liefert ausschliesslich **generische, informatorische** Signale:

- Die LLM-Prompts instruieren explizit zu deskriptiver, analytischer Sprache
  ("RSI ueberkauft", "Kurs 5% ueber 20-Tage-Durchschnitt") statt imperativer
  Handlungsaufforderungen ("Jetzt verkaufen!").
- Jede Telegram-Nachricht enthaelt einen expliziten Disclaimer: "Dies ist eine
  automatisiert generierte, generische Information und keine personalisierte
  Anlageberatung."
- Es findet keine automatische Orderausfuehrung statt (siehe CLAUDE.md
  Guardrail: "kein echtes Order-Routing ohne explizite Rueckfrage").
- Keine Beruecksichtigung individueller Nutzerumstaende (Portfolio, Risikoprofil,
  finanzielle Situation) in der Analyse.

## Alternativen
- **Vollstaendig personalisierte Beratung mit Portfolio-Kontext**: verworfen,
  da dies eine BaFin-Zulassung erfordern wuerde.
- **Kein rechtlicher Disclaimer**: verworfen, da dies das Risiko einer
  Fehlinterpretation als Beratung erhoeht.

## Konsequenzen
- Jede neue Formulierung in Prompts oder Benachrichtigungstexten muss gegen
  diese Guardrail geprueft werden, bevor sie gemerged wird.
- Das System bleibt bewusst "dumm" gegenueber individuellen Nutzerdaten -
  es analysiert nur den Markt, nicht das Depot des Nutzers.
