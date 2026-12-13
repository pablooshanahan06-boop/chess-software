package es.ulpgc.chess.application.port.out;

import es.ulpgc.chess.application.event.GameEvent;

/**
 * Puerto de salida para avisar de cambios. El caso de uso solo conoce esta interfaz,
 * nunca la conexión HTTP que acabará enviando el aviso (inversión de dependencias).
 */
public interface EventPublisher {

    /** Objeto nulo: no avisa a nadie. Útil cuando no hay nadie escuchando, como en algunos tests. */
    EventPublisher NONE = event -> { };

    void publish(GameEvent event);
}
