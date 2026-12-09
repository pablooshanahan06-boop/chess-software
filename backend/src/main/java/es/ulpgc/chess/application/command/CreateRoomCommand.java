package es.ulpgc.chess.application.command;

import es.ulpgc.chess.domain.user.UserId;

/** Datos para crear una sala. name puede venir vacío: entonces se usa "Sala de <apodo>". */
public record CreateRoomCommand(UserId host, String name) {
}
