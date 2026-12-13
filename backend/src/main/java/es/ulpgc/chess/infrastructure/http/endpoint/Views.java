package es.ulpgc.chess.infrastructure.http.endpoint;

import es.ulpgc.chess.domain.Fen;
import es.ulpgc.chess.domain.game.Game;
import es.ulpgc.chess.domain.game.GameId;
import es.ulpgc.chess.domain.game.MoveRecord;
import es.ulpgc.chess.domain.room.Room;
import es.ulpgc.chess.domain.user.User;
import es.ulpgc.chess.domain.user.UserId;

import java.util.LinkedHashMap;
import java.util.Map;

/** Convierte los objetos del dominio en mapas que se envían como JSON. El dominio no sabe nada de JSON. */
final class Views {

    private Views() {
    }

    static Map<String, Object> user(User user) {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("id", user.id().value());
        v.put("nickname", user.nickname());
        return v;
    }

    static Map<String, Object> room(Room room) {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("id", room.id().value());
        v.put("code", room.code().value());
        v.put("name", room.name());
        v.put("host", room.host().value());
        v.put("guest", room.guestId().map(UserId::value).orElse(null));
        v.put("gameId", room.game().map(GameId::value).orElse(null));
        v.put("waiting", room.isWaiting());
        v.put("createdAt", room.createdAt().toString());
        return v;
    }

    static Map<String, Object> game(Game game) {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("id", game.id().value());
        v.put("roomId", game.roomId().value());
        v.put("white", game.white().value());
        v.put("black", game.black().value());
        v.put("fen", Fen.write(game.position()));
        v.put("turn", game.position().turn().name());
        v.put("status", game.status().name());
        v.put("moveCount", game.moveCount());
        v.put("winner", game.winner().map(UserId::value).orElse(null));
        return v;
    }

    static Map<String, Object> move(MoveRecord record) {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("number", record.number());
        v.put("player", record.player().value());
        v.put("from", record.move().from().name());
        v.put("to", record.move().to().name());
        v.put("promotion", record.move().isPromotion() ? record.move().promotion().name() : null);
        v.put("playedAt", record.playedAt().toString());
        return v;
    }
}
