package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.PieceType;
import java.util.ArrayList;

import java.util.List;

/**
 * Generates the moves a side may play in a given position.
 *
 * <p>This class exists because of a question no single piece can answer. A
 * piece knows how it moves; it does not know the rule that applies to every
 * piece at once: <strong>you may not leave your own king attacked.</strong>
 * That rule needs the whole board, and it arrives in M5. This week the class
 * is where the generation loop lives, moved out of {@code Game}, so that when
 * the rule arrives it has a home.
 *
 * <p>Notice what this class is not. It holds no state: no board, no side to
 * move, no history. Everything it needs arrives as a parameter, so its methods
 * are {@code static} and it cannot be instantiated. Ask it the same question
 * about the same board twice and you get the same answer.
 *
 * <p>Nothing outside the {@code engine} package needs this class. The view and
 * {@code Main} talk to {@link Game}, which decides what "legal" means. That is
 * why one of the two methods below has no access modifier.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Every move {@code color} may legally play in the given position.
     *
     * <p>At M4 this is {@link #pseudoLegalMoves} unfiltered: the right colour
     * and the right geometry. M5 adds the one global rule, king safety, here
     * and only here. {@code Game.legalMoves()} calls this and does not change
     * when it tightens.
     */
    public static List<Move> legalMoves(Board board, Color color) {
    List<Move> legalMoves = new ArrayList<>();

    for (Move move : pseudoLegalMoves(board, color)) {
        board.apply(move);

        boolean leavesKingInCheck = isInCheck(board, color);

        board.undo(move);

        if (!leavesKingInCheck) {
            legalMoves.add(move);
        }
    }

    return legalMoves;
}
/**
 * Generates legal moves using the complete game state.
 */
public static List<Move> legalMoves(Game game) {
    List<Move> legalMoves = new ArrayList<>();

    for (Move move : pseudoLegalMoves(game)) {
        game.board().apply(move);

        boolean leavesKingInCheck =
                isInCheck(game.board(), game.sideToMove());

        game.board().undo(move);

        if (!leavesKingInCheck) {
            legalMoves.add(move);
        }
    }

    return legalMoves;
}

/**
 * Normal piece moves plus castling moves.
 */
private static List<Move> pseudoLegalMoves(Game game) {
    List<Move> moves = new ArrayList<>();

    moves.addAll(pseudoLegalMoves(game.board(), game.sideToMove()));
    moves.addAll(castlingMoves(game));
    moves.addAll(enPassantMoves(game));

    return moves;
}
private static List<Move> enPassantMoves(Game game) {
    List<Move> moves = new ArrayList<>();

    Position target = game.enPassantTarget();

    if (target == null) {
        return moves;
    }

    Board board = game.board();
    Color color = game.sideToMove();
    int direction = color.pawnDirection();
    int pawnRank = target.rank() - direction;

    if (!Position.isOnBoard(target.file(), pawnRank)) {
        return moves;
    }

    for (int fileOffset : new int[] {-1, 1}) {
        int pawnFile = target.file() + fileOffset;

        if (!Position.isOnBoard(pawnFile, pawnRank)) {
            continue;
        }

        Position pawnPosition = new Position(pawnFile, pawnRank);
        Position capturedPosition = new Position(target.file(), pawnRank);

        Piece pawn = board.pieceAt(pawnPosition);
        Piece capturedPawn = board.pieceAt(capturedPosition);

        if (pawn != null
                && pawn.type() == PieceType.PAWN
                && pawn.color() == color
                && capturedPawn != null
                && capturedPawn.type() == PieceType.PAWN
                && capturedPawn.color() != color
                && board.isEmpty(target)) {

            moves.add(Move.enPassant(
                    pawnPosition,
                    target,
                    pawn,
                    capturedPawn
            ));
        }
    }

    return moves;
}

private static List<Move> castlingMoves(Game game) {
    List<Move> moves = new ArrayList<>();

    Board board = game.board();
    Color color = game.sideToMove();
    Color opponent = color.opposite();

    int homeRank = color == Color.WHITE ? 0 : 7;
    Position kingFrom = new Position(4, homeRank);
    Piece king = board.pieceAt(kingFrom);

    if (king == null
            || king.type() != PieceType.KING
            || king.color() != color
            || isInCheck(board, color)) {
        return moves;
    }

    // King-side castling: e1g1 or e8g8.
    if (game.canCastleKingSide(color)
            && isCorrectRook(board, 7, homeRank, color)
            && board.isEmpty(new Position(5, homeRank))
            && board.isEmpty(new Position(6, homeRank))
            && !isAttacked(board, new Position(5, homeRank), opponent)
            && !isAttacked(board, new Position(6, homeRank), opponent)) {

        moves.add(Move.castle(
                kingFrom,
                new Position(6, homeRank),
                king,
                true
        ));
    }

    // Queen-side castling: e1c1 or e8c8.
    if (game.canCastleQueenSide(color)
            && isCorrectRook(board, 0, homeRank, color)
            && board.isEmpty(new Position(1, homeRank))
            && board.isEmpty(new Position(2, homeRank))
            && board.isEmpty(new Position(3, homeRank))
            && !isAttacked(board, new Position(3, homeRank), opponent)
            && !isAttacked(board, new Position(2, homeRank), opponent)) {

        moves.add(Move.castle(
                kingFrom,
                new Position(2, homeRank),
                king,
                false
        ));
    }

    return moves;
}

private static boolean isCorrectRook(
        Board board,
        int file,
        int rank,
        Color color) {

    Piece rook = board.pieceAt(new Position(file, rank));

    return rook != null
            && rook.color() == color
            && rook.type() == PieceType.ROOK;
}


    /**
     * Every geometrically possible move for {@code color}, king safety aside.
     *
     * <p>This is the loop from session 6 §3 and M3's {@code Game.legalMoves()},
     * moved here unchanged. Note how little it knows: it never asks what kind
     * of piece it is looking at. It asks each piece for its own moves.
     *
     * <p>Package-private on purpose. Only {@code Game} and this class's tests,
     * both in {@code engine}, may call it. A view that wants the moves asks
     * {@code Game}.
     */
    static List<Move> pseudoLegalMoves(Board board, Color color) {

    List<Move> moves = new ArrayList<>();

    for (Position from : board.positionsOf(color)) {
        moves.addAll(board.pieceAt(from).pseudoLegalMoves(board, from));
    }

    return moves;
}

/**
 * Returns whether the king of {@code color} is currently attacked by
 * the opposing color. A side with no king is not considered in check.
 */


/**
 * Returns whether any piece of {@code attacker} attacks {@code target}.
 */


/**
 * Returns true if any piece of {@code attacker} attacks {@code target}.
 */

/**
 * Returns the current game status for {@code sideToMove}.
 *
 * <p>This method is implemented in the next step. For now, it is only
 * present so the project can compile while the rest of M6 is added.
 *
 * @param board the current board
 * @param sideToMove the side whose turn it is
 * @return the current game status
 */
public static GameStatus status(Board board, Color sideToMove) {
    boolean inCheck = isInCheck(board, sideToMove);
    boolean hasLegalMoves = !legalMoves(board, sideToMove).isEmpty();

    if (inCheck && !hasLegalMoves) {
        return GameStatus.CHECKMATE;
    } else if (!inCheck && !hasLegalMoves) {
        return GameStatus.STALEMATE;
    } else if (inCheck) {
        return GameStatus.CHECK;
    } else {
        return GameStatus.IN_PROGRESS;
    }
}
public static boolean isAttacked(
        Board board,
        Position target,
        Color attacker) {

    for (Position from : board.positionsOf(attacker)) {
        Piece piece = board.pieceAt(from);

        if (piece.attacks(board, from, target)) {
            return true;
        }
    }

    return false;
}


/**
 * Returns true if the king of {@code color} is attacked by the opposing
 * color. A side without a king is not in check.
 */
public static boolean isInCheck(Board board, Color color) {
    Position king = board.kingPosition(color);

    if (king == null) {
        return false;
    }

    return isAttacked(board, king, color.opposite());
}


}
