package edu.sfsu.csc413.chess.model;

/**
 * A single chess move, including special-move information needed for apply
 * and undo.
 */
public record Move(
        Position from,
        Position to,
        Piece moved,
        Piece captured,
        PieceType promotesTo,
        Special special) {

    public enum Special {
        NONE,
        CASTLE_KINGSIDE,
        CASTLE_QUEENSIDE,
        EN_PASSANT
    }

    /**
     * Compatibility constructor for ordinary moves and existing tests.
     */
    public Move(
            Position from,
            Position to,
            Piece moved,
            Piece captured,
            PieceType promotesTo) {
        this(from, to, moved, captured, promotesTo, Special.NONE);
    }

    public static Move quiet(Position from, Position to, Piece moved) {
        return new Move(from, to, moved, null, null);
    }

    public static Move capture(
            Position from,
            Position to,
            Piece moved,
            Piece captured) {
        return new Move(from, to, moved, captured, null);
    }

    public static Move promotion(
            Position from,
            Position to,
            Piece moved,
            Piece captured,
            PieceType promotesTo) {
        return new Move(from, to, moved, captured, promotesTo);
    }

    public static Move castle(
            Position from,
            Position to,
            Piece king,
            boolean kingSide) {
        return new Move(
                from,
                to,
                king,
                null,
                null,
                kingSide
                        ? Special.CASTLE_KINGSIDE
                        : Special.CASTLE_QUEENSIDE
        );
    }

    public static Move enPassant(
            Position from,
            Position to,
            Piece capturingPawn,
            Piece capturedPawn) {
        return new Move(
                from,
                to,
                capturingPawn,
                capturedPawn,
                null,
                Special.EN_PASSANT
        );
    }

    public boolean isCapture() {
        return captured != null;
    }

    public boolean isPromotion() {
        return promotesTo != null;
    }

    public boolean isCastle() {
        return special == Special.CASTLE_KINGSIDE
                || special == Special.CASTLE_QUEENSIDE;
    }

    public boolean isKingSideCastle() {
        return special == Special.CASTLE_KINGSIDE;
    }

    public boolean isQueenSideCastle() {
        return special == Special.CASTLE_QUEENSIDE;
    }

    public boolean isEnPassant() {
        return special == Special.EN_PASSANT;
    }

    @Override
    public String toString() {
        String result = from.toString() + to.toString();

        if (isPromotion()) {
            result += Character.toLowerCase(promotesTo.symbol());
        }

        return result;
    }
}