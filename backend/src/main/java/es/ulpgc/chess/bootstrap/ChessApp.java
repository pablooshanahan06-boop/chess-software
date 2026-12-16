package es.ulpgc.chess.bootstrap;

import es.ulpgc.chess.application.port.out.GameRepository;
import es.ulpgc.chess.application.port.out.IdGenerator;
import es.ulpgc.chess.application.port.out.MoveLog;
import es.ulpgc.chess.application.port.out.RoomCodeGenerator;
import es.ulpgc.chess.application.port.out.RoomRepository;
import es.ulpgc.chess.application.port.out.UserRepository;
import es.ulpgc.chess.application.usecase.CreateRoomUseCase;
import es.ulpgc.chess.application.usecase.GetGameUseCase;
import es.ulpgc.chess.application.usecase.GetHistoryUseCase;
import es.ulpgc.chess.application.usecase.GetTimelineUseCase;
import es.ulpgc.chess.application.usecase.JoinRoomUseCase;
import es.ulpgc.chess.application.usecase.ListOpenRoomsUseCase;
import es.ulpgc.chess.application.usecase.PlayMoveUseCase;
import es.ulpgc.chess.application.usecase.RegisterUserUseCase;
import es.ulpgc.chess.domain.rules.ChessRules;
import es.ulpgc.chess.infrastructure.file.JsonlGameRepository;
import es.ulpgc.chess.infrastructure.file.JsonlMoveLog;
import es.ulpgc.chess.infrastructure.file.JsonlRoomRepository;
import es.ulpgc.chess.infrastructure.events.RoomBroadcaster;
import es.ulpgc.chess.infrastructure.file.JsonlUserRepository;
import es.ulpgc.chess.infrastructure.http.ChessHttpServer;
import es.ulpgc.chess.infrastructure.http.Endpoint;
import es.ulpgc.chess.infrastructure.http.ErrorMapper;
import es.ulpgc.chess.infrastructure.http.Route;
import es.ulpgc.chess.infrastructure.http.Router;
import es.ulpgc.chess.infrastructure.http.endpoint.CreateRoomEndpoint;
import es.ulpgc.chess.infrastructure.http.endpoint.GetGameEndpoint;
import es.ulpgc.chess.infrastructure.http.endpoint.HistoryEndpoint;
import es.ulpgc.chess.infrastructure.http.endpoint.JoinRoomEndpoint;
import es.ulpgc.chess.infrastructure.http.endpoint.ListRoomsEndpoint;
import es.ulpgc.chess.infrastructure.http.endpoint.PlayMoveEndpoint;
import es.ulpgc.chess.infrastructure.http.endpoint.RegisterUserEndpoint;
import es.ulpgc.chess.infrastructure.http.endpoint.TimelineEndpoint;
import es.ulpgc.chess.infrastructure.http.sse.RoomEventStream;
import es.ulpgc.chess.infrastructure.log.LoggingMoveLog;
import es.ulpgc.chess.infrastructure.memory.RandomRoomCodeGenerator;
import es.ulpgc.chess.infrastructure.memory.UuidIdGenerator;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Raíz de composición: el único sitio donde se eligen las implementaciones y se conectan.
 * Cada objeto se crea una vez y se pasa por constructor a quien lo necesita.
 * Por eso no hace falta ningún Singleton: hay un solo repositorio porque se crea uno solo,
 * no porque un método estático lo obligue.
 */
public final class ChessApp {

    private ChessApp() {
    }

    public static ChessHttpServer server(Path dataDir, Clock clock) {
        UserRepository users = new JsonlUserRepository(dataDir);
        RoomRepository rooms = new JsonlRoomRepository(dataDir);
        GameRepository games = new JsonlGameRepository(dataDir);
        MoveLog moves = new LoggingMoveLog(new JsonlMoveLog(dataDir));
        IdGenerator ids = new UuidIdGenerator();
        RoomCodeGenerator codes = new RandomRoomCodeGenerator();
        ChessRules rules = ChessRules.standard();
        RoomBroadcaster events = new RoomBroadcaster();

        Map<Route, Endpoint> routes = new LinkedHashMap<>();
        routes.put(new Route("POST", "/users"), new RegisterUserEndpoint(new RegisterUserUseCase(users, ids)));
        routes.put(new Route("GET", "/rooms"), new ListRoomsEndpoint(new ListOpenRoomsUseCase(rooms)));
        routes.put(new Route("POST", "/rooms"), new CreateRoomEndpoint(new CreateRoomUseCase(rooms, users, ids, codes, clock)));
        routes.put(new Route("POST", "/rooms/join"), new JoinRoomEndpoint(new JoinRoomUseCase(rooms, users, games, ids, clock, events)));
        routes.put(new Route("GET", "/games/{id}"), new GetGameEndpoint(new GetGameUseCase(games)));
        routes.put(new Route("POST", "/games/{id}/moves"), new PlayMoveEndpoint(new PlayMoveUseCase(games, moves, rules, clock, events)));
        GetHistoryUseCase history = new GetHistoryUseCase(games, moves);
        routes.put(new Route("GET", "/games/{id}/moves"), new HistoryEndpoint(history));
        routes.put(new Route("GET", "/games/{id}/timeline"), new TimelineEndpoint(new GetTimelineUseCase(history)));

        return new ChessHttpServer(new Router(routes), new ErrorMapper(),
                new RoomEventStream(events, Duration.ofSeconds(15)));
    }
}
