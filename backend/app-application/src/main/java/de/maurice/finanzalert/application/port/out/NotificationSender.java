package de.maurice.finanzalert.application.port.out;

import de.maurice.finanzalert.domain.model.NotificationEvent;
import de.maurice.finanzalert.domain.model.Quote;
import de.maurice.finanzalert.domain.model.TradingSignal;

/**
 * Port zum Versand von Benachrichtigungen. Implementiert durch Telegram.
 * Quote wird zusaetzlich zum Signal uebergeben, damit der Adapter Preis/Veraenderung
 * anzeigen kann, ohne dass TradingSignal selbst Preisdaten tragen muesste.
 */
public interface NotificationSender {

    NotificationEvent send(TradingSignal signal, Quote quote);
}
