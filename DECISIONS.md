# M8 Decisions

## 1. Castling rights

**Context.** The board alone cannot tell whether a king or rook moved earlier. A king and rook may be sitting on their original squares even after castling has become illegal.

**Options.** I considered inferring castling rights from the current board, or storing four separate rights in `Game`. Inferring from the board would be incorrect because the board does not remember previous moves.

**Decision.** I store four boolean castling-right fields in `Game`: white kingside, white queenside, black kingside, and black queenside. `Game.updateStateAfterMove()` removes the appropriate rights when a king or rook moves and when a rook is captured on its home square. `GameState` saves the rights before each move so `undoLastMove()` can restore them.

**How we'd know it's wrong.** Kiwipete perft would have the wrong counts, especially after a king or rook moves. The Kiwipete depth-2 count of 2,039 checks this behavior.

## 2. En-passant state

**Context.** En passant is possible only immediately after a pawn moves two squares. The current board does not show whether the adjacent pawn made that move on the previous turn.

**Options.** I considered searching the move history every time moves are generated, or storing the en-passant target square directly in `Game`. Searching history would make move generation depend on reconstructing previous moves.

**Decision.** `Game` stores `enPassantTarget`, which is the square skipped by the pawn. It is set after a two-square pawn move and cleared after every other move. `Fen.load()` initializes it from the fourth FEN field. `MoveGenerator.enPassantMoves()` uses it to create an en-passant move.

**How we'd know it's wrong.** Position 3 perft would be incorrect at depths 3 and 4. The published counts of 2,812 and 43,238 check both the one-move timing and the later recursive branches.

## 3. Representation and undo

**Context.** A normal move only moves one piece from one square to another. Castling also moves a rook, and en passant removes a pawn from a square other than the destination.

**Options.** I considered identifying special moves by their coordinates, or adding explicit special-move information to `Move`. Coordinate checks would scatter special-case logic throughout the engine.

**Decision.** `Move` has a `Special` value: `NONE`, `CASTLE_KINGSIDE`, `CASTLE_QUEENSIDE`, or `EN_PASSANT`. `Board.apply()` and `Board.undo()` use that value to move the rook or remove and restore the captured pawn. `GameState` separately stores castling and en-passant state so undo restores both the board and the game history state.

**How we'd know it's wrong.** Perft would produce the right count once and a wrong count on a later run, or a direct castle/en-passant undo test would leave pieces or state in the wrong places. The full 11-case perft test currently passes repeatedly.
