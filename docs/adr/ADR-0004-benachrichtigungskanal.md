# ADR-0004: Benachrichtigungskanal

## Status
Akzeptiert

## Kontext
Signale muessen zeitnah und zuverlaessig auf das Handy des Nutzers gelangen.

## Entscheidung
Telegram Bot API wird als alleiniger Benachrichtigungskanal verwendet
(`NotificationSender`-Port, `TelegramClient`-Adapter).

## Alternativen
- **WhatsApp Business API**: urspruenglich geplant, aber verworfen - erfordert
  eine Meta-Business-Verifizierung und einen zugelassenen Nachrichtentemplate-
  Prozess, der fuer ein Solo-Lernprojekt unverhaeltnismaessig aufwendig ist.
- **E-Mail**: als `Channel`-Enum-Wert vorgesehen (`NotificationEvent.Channel`),
  aber nicht implementiert - Push-Charakter fehlt.

## Konsequenzen
- Telegram-Nachrichten sind MarkdownV2-formatiert und enthalten: Kurs,
  prozentuale Veraenderung, Konfidenz, optional ISIN/WKN (bei
  Watchlist-Symbolen), Begruendung, Risikohinweise, rechtlichen Disclaimer
  (ADR-0001) und einen vollen deutschen Zeitstempel
  (`dd.MM.yyyy HH:mm 'Uhr'`, Zeitzone Europe/Berlin).
- `NotificationSender` bleibt ein Port - ein spaeterer E-Mail- oder Push-
  Adapter kann ergaenzt werden, ohne den Use-Case anzufassen.
