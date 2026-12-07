package edu.sfsu.csc413.chess.model;

import java.util.ArrayList;
import java.util.List;

public class Board {

    private final Piece[][] squares;

    public Board() {
        squares = new Piece[8][8];
    }

    public Piece pieceAt(Position position) {
        return squares[position.file()][position.rank()];
    }

    public boolean isEmpty(Position position) {
        return pieceAt(position) == null;
    }

    public void place(Position position, Piece piece) {
        squares[position.file()][position.rank()] = piece;
    }

    public List<Position> positionsOf(Color color) {
        List<Position> positions = new ArrayList<>();

        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                Piece piece = squares[file][rank];

                if (piece != null && piece.color() == color) {
                    positions.add(new Position(file, rank));
                }
            }
        }

        return positions;
    }

    /**
 * Returns the position of the king belonging to {@code color}, or
 * {@code null} if that side has no king on the board.
 */
    public Position kingPosition(Color color) {
        for (Position position : positionsOf(color)) {
            if (pieceAt(position).type() == PieceType.KING) {
                return position;
            }
        }

        return null;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        for (int rank = 7; rank >= 0; rank--) {
            int emptyCount = 0;

            for (int file = 0; file < 8; file++) {
                Piece piece = squares[file][rank];

                if (piece == null) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        result.append(emptyCount);
                        emptyCount = 0;
                    }

                    result.append(piece.symbol());
                }
            }

            if (emptyCount > 0) {
                result.append(emptyCount);
            }

            if (rank > 0) {
                result.append('/');
            }
        }

        return result.toString();
    }
    public void apply(Move move) {
    if (move.isKingSideCastle() || move.isQueenSideCastle()) {
        applyCastle(move);
    } else if (move.isEnPassant()) {
        place(move.from(), null);
        place(move.to(), move.moved());
        place(enPassantCapturedSquare(move), null);
    } else {
        place(move.from(), null);

        if (move.isPromotion()) {
            Piece promotedPiece = createPromotedPiece(
                    move.promotesTo(),
                    move.moved().color()
            );
            place(move.to(), promotedPiece);
        } else {
            place(move.to(), move.moved());
        }
    }
}

public void undo(Move move) {
    if (move.isKingSideCastle() || move.isQueenSideCastle()) {
        undoCastle(move);
    } else if (move.isEnPassant()) {
        place(move.to(), null);
        place(move.from(), move.moved());
        place(enPassantCapturedSquare(move), move.captured());
    } else {
        place(move.from(), move.moved());
        place(move.to(), move.captured());
    }
}

private void applyCastle(Move move) {
    place(move.from(), null);
    place(move.to(), move.moved());

    Position rookFrom = castleRookFrom(move);
    Position rookTo = castleRookTo(move);

    place(rookTo, pieceAt(rookFrom));
    place(rookFrom, null);
}

private void undoCastle(Move move) {
    place(move.to(), null);
    place(move.from(), move.moved());

    Position rookFrom = castleRookFrom(move);
    Position rookTo = castleRookTo(move);

    place(rookFrom, pieceAt(rookTo));
    place(rookTo, null);
}

private Position castleRookFrom(Move move) {
    int homeRank = move.moved().color() == Color.WHITE ? 0 : 7;
    int rookFile = move.isKingSideCastle() ? 7 : 0;
    return new Position(rookFile, homeRank);
}

private Position castleRookTo(Move move) {
    int homeRank = move.moved().color() == Color.WHITE ? 0 : 7;
    int rookFile = move.isKingSideCastle() ? 5 : 3;
    return new Position(rookFile, homeRank);
}

private Position enPassantCapturedSquare(Move move) {
    return new Position(move.to().file(), move.from().rank());
}

// We use a private switch here to avoid making the model
// package depend on the factory package. The tradeoff is
// duplicating the piece-construction logic.
private Piece createPromotedPiece(PieceType type, Color color) {
    return switch (type) {
        case QUEEN -> new Queen(color);
        case ROOK -> new Rook(color);
        case BISHOP -> new Bishop(color);
        case KNIGHT -> new Knight(color);
        default -> throw new IllegalArgumentException(
                "Invalid promotion type: " + type
        );
    };
}
}
