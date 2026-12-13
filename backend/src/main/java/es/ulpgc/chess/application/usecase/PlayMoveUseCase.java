package es.ulpgc.chess.application.usecase;

import es.ulpgc.chess.application.command.PlayMoveCommand;
import es.ulpgc.chess.application.event.GameEvent;
import es.ulpgc.chess.application.error.NotFoundException;
import es.ulpgc.chess.application.port.in.PlayMove;
import es.ulpgc.chess.application.port.out.EventPublisher;
import es.ulpgc.chess.application.port.out.GameRepository;
import es.ulpgc.chess.application.port.out.MoveLog;
import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.MoveRecord;
import es.ulpgc.chess.domain.rules.ChessRules;

import java.time.Clock;

/**
 * Carga la partida, deja que el dominio decida si el movimiento vale
 * (turno, legalidad, partida terminada) y guarda el resultado.
 * El caso de uso no sabe nada de ajedrez: solo coordina.
 */
public final class PlayMoveUseCase implements PlayMove {

    private final GameRepository games;
    private final MoveLog log;
    private final ChessRules rules;
    private final Clock clock;
    private final EventPublisher events;

    public PlayMoveUseCase(GameRepository games, MoveLog log, ChessRules rules, Clock clock,
                           EventPublisher events) {
        this.games = games;
        this.log = log;
        this.rules = rules;
        this.clock = clock;
        this.events = events;
    }

    /** synchronized: punto único de serialización para que dos jugadas no se pisen. */
    @Override
    public synchronized Game play(PlayMoveCommand command) {
        Game game = games.find(command.gameId()).orElseThrow(() -> NotFoundException.game(command.gameId()));
        Game updated = game.play(command.player(), command.move(), rules);
        games.save(updated);
        log.append(new MoveRecord(updated.id(), updated.moveCount(), command.player(), command.move(), clock.instant()));
        events.publish(GameEvent.movePlayed(updated.roomId(), updated.id(), updated.moveCount()));
        return updated;
    }
}
