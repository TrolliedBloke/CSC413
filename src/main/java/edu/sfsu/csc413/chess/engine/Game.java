package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;



/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} is built by composition: it <em>has</em> a board, a history,
 * and a side to move, and it owns all three. Nothing else holds them.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();
    private final List<GameState> stateHistory = new ArrayList<>();

    private Color sideToMove;

    private record GameState(
        boolean whiteKingSideCastle,
        boolean whiteQueenSideCastle,
        boolean blackKingSideCastle,
        boolean blackQueenSideCastle,
        Position enPassantTarget) {
}

    /**
 * Starts a game from the standard opening position.
 */
public Game() {
    this(
            BoardFactory.standard(),
            Color.WHITE,
            true,
            true,
            true,
            true,
            null
    );
}

/**
 * Starts a game from a given board without special-move history.
 *
 * <p>This preserves compatibility with the existing tests.
 */
public Game(Board board, Color sideToMove) {
    this(board, sideToMove, false, false, false, false, null);
}

/**
 * Starts a game with the complete state needed for special moves.
 */
public Game(
        Board board,
        Color sideToMove,
        boolean whiteKingSideCastle,
        boolean whiteQueenSideCastle,
        boolean blackKingSideCastle,
        boolean blackQueenSideCastle,
        Position enPassantTarget) {

    this.board = board;
    this.sideToMove = sideToMove;
    this.whiteKingSideCastle = whiteKingSideCastle;
    this.whiteQueenSideCastle = whiteQueenSideCastle;
    this.blackKingSideCastle = blackKingSideCastle;
    this.blackQueenSideCastle = blackQueenSideCastle;
    this.enPassantTarget = enPassantTarget;
}

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }
    private boolean whiteKingSideCastle;
private boolean whiteQueenSideCastle;
private boolean blackKingSideCastle;
private boolean blackQueenSideCastle;

private Position enPassantTarget;

    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    

    /**
     * Every move the side to move may play right now.
     *
     * <p>At M3 "legal" means the right colour and the right geometry: every
     * pseudo-legal move of every piece belonging to {@link #sideToMove()}. King
     * safety arrives in M5 and tightens this method without changing its name
     * or its callers.
     */

    public boolean canCastleKingSide(Color color) {
    return color == Color.WHITE
            ? whiteKingSideCastle
            : blackKingSideCastle;
}

public boolean canCastleQueenSide(Color color) {
    return color == Color.WHITE
            ? whiteQueenSideCastle
            : blackQueenSideCastle;
}

public Position enPassantTarget() {
    return enPassantTarget;
}
    public List<Move> legalMoves() {
    return MoveGenerator.legalMoves(this);
}

/**
 * Returns the current status of the game for the side to move.
 *
 * @return the current game status
 */
public GameStatus status() {
    return MoveGenerator.status(board, sideToMove);
}

/**
 * Returns whether the game has ended.
 *
 * @return true if the game is checkmate or stalemate
 */
public boolean isGameOver() {
    return status().isGameOver();
}
    
    

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        for (Move move : legalMoves()) {
            if(move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }

        return Optional.empty();
    }

    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */
    public void play(Move move) {
    if (!legalMoves().contains(move)) {
        throw new IllegalArgumentException("Illegal Move: " + move);
    }

    stateHistory.add(new GameState(
            whiteKingSideCastle,
            whiteQueenSideCastle,
            blackKingSideCastle,
            blackQueenSideCastle,
            enPassantTarget
    ));

    board.apply(move);
    updateStateAfterMove(move);
    history.add(move);
    sideToMove = sideToMove.opposite();
}

    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>Undo costs us almost nothing because {@link Move} already records what
     * was captured. In Week 10 this becomes the Command pattern proper.
     */
    public Optional<Move> undoLastMove() {
    if (history.isEmpty()) {
        return Optional.empty();
    }

    Move lastMove = history.remove(history.size() - 1);
    board.undo(lastMove);

    GameState previousState =
            stateHistory.remove(stateHistory.size() - 1);

    whiteKingSideCastle = previousState.whiteKingSideCastle();
    whiteQueenSideCastle = previousState.whiteQueenSideCastle();
    blackKingSideCastle = previousState.blackKingSideCastle();
    blackQueenSideCastle = previousState.blackQueenSideCastle();
    enPassantTarget = previousState.enPassantTarget();

    sideToMove = sideToMove.opposite();
    return Optional.of(lastMove);
}

private void updateStateAfterMove(Move move) {
    Piece moved = move.moved();
    Color color = moved.color();

    if (moved.type() == PieceType.KING) {
        revokeKingCastlingRights(color);
    }

    if (moved.type() == PieceType.ROOK) {
        revokeRookCastlingRight(color, move.from());
    }

    if (move.isCapture()
            && !move.isEnPassant()
            && move.captured().type() == PieceType.ROOK) {
        revokeRookCastlingRight(
                move.captured().color(),
                move.to()
        );
    }

    enPassantTarget = null;

    if (moved.type() == PieceType.PAWN
            && Math.abs(move.to().rank() - move.from().rank()) == 2) {
        enPassantTarget = new Position(
                move.from().file(),
                (move.from().rank() + move.to().rank()) / 2
        );
    }
}

private void revokeKingCastlingRights(Color color) {
    if (color == Color.WHITE) {
        whiteKingSideCastle = false;
        whiteQueenSideCastle = false;
    } else {
        blackKingSideCastle = false;
        blackQueenSideCastle = false;
    }
}

private void revokeRookCastlingRight(Color color, Position position) {
    int homeRank = color == Color.WHITE ? 0 : 7;

    if (position.rank() != homeRank) {
        return;
    }

    if (color == Color.WHITE && position.file() == 0) {
        whiteQueenSideCastle = false;
    } else if (color == Color.WHITE && position.file() == 7) {
        whiteKingSideCastle = false;
    } else if (color == Color.BLACK && position.file() == 0) {
        blackQueenSideCastle = false;
    } else if (color == Color.BLACK && position.file() == 7) {
        blackKingSideCastle = false;
    }
}

    
}
