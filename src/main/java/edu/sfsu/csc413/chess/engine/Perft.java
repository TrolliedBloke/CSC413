package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.List;

public final class Perft {

    private Perft() {
    }

    public static long count(Game game, int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Depth cannot be negative");
        }

        if (depth == 0) {
            return 1;
        }

        long count = 0;
        List<Move> moves = List.copyOf(game.legalMoves());

        for (Move move : moves) {
            game.play(move);
            count += count(game, depth - 1);
            game.undoLastMove();
        }

        return count;
    }
}