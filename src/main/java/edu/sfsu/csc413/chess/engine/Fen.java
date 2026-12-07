package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

public final class Fen {

    private Fen() {
    }

    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }

        String[] fields = fen.trim().split("\\s+");

        if (fields.length != 6) {
            throw new IllegalArgumentException(
                    "FEN must contain six fields");
        }

        Board board = BoardFactory.fromFen(fen);

        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException(
                    "Invalid side-to-move field: " + fields[1]);
        };

        String castling = fields[2];

        if (!castling.equals("-")
                && !castling.matches("[KQkq]+")) {
            throw new IllegalArgumentException(
                    "Invalid castling field: " + castling);
        }

        Position enPassantTarget = fields[3].equals("-")
                ? null
                : Position.parse(fields[3]);

        return new Game(
                board,
                sideToMove,
                castling.contains("K"),
                castling.contains("Q"),
                castling.contains("k"),
                castling.contains("q"),
                enPassantTarget
        );
    }
}