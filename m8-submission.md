# M8 Submission

## 1. Group

Alone.

## 2. Tools

I used ChatGPT Codex with the GPT-5.6 model to discuss the assignment, inspect my code, design the changes, and debug the perft results. I ran the code and tests myself.

## 3. The gap

Before M8, the engine remembered the current board, the side to move, and the move history, but it did not remember castling rights or the en-passant target square. `Game.legalMoves()` passed only the board and color to `MoveGenerator`, so move generation could not use previous-game information.

The main classes expected to change were `Game`, `Move`, `Board`, and `MoveGenerator`. I also needed new `Fen` and `Perft` classes and a new `PerftTest`.

The final changes touched those classes. `Game` now stores castling rights, the en-passant target, and previous state snapshots. `Move` identifies special moves. `Board` applies and undoes special moves. `MoveGenerator` creates castling and en-passant moves. `Fen` loads the complete position state, and `Perft` recursively counts legal move sequences.

## 4. Requests

My main request was:

> lets go through this together step by step. and I can paste the code to complete the assignment

During the process, I also asked:

> I cant find the line of code you want me to switch in this file

and:

> can you clarify more where the code you gave me is supposed to go

I pasted my existing source files and test output as I worked. The responses provided incremental code changes for the perft test, FEN loading, special-move representation, board apply/undo, castling, en passant, and game-state restoration.

## 5. The first red

The first red test was the new `PerftTest`. All eleven cases failed because `Fen` and `Perft` had not been implemented yet. The existing tests remained green.

After adding the initial FEN and perft implementations, the first actual Kiwipete results were:

| Depth | Expected | Actual |
| ----: | -------: | -----: |
|     1 |       48 |     46 |
|     2 |    2,039 |  1,865 |
|     3 |   97,862 | 86,585 |

Position 3 initially produced 2,810 instead of 2,812 at depth 3 and 43,087 instead of 43,238 at depth 4.

## 6. A bug perft found

Perft first showed that Kiwipete was missing two moves at depth 1. Those were the two legal castling moves.

After castling was added, depth 1 passed, but Kiwipete depth 2 produced 2,038 instead of 2,039. The cause was that castling rights were not yet being updated and restored when kings or rooks moved. I fixed this in `Game.java` by storing a `GameState` before each move, updating castling rights in `updateStateAfterMove()`, and restoring the saved state in `undoLastMove()`.

Perft also showed that Position 3 was missing en-passant branches. I fixed this by storing the en-passant target square after a pawn moves two squares and generating en-passant moves in `MoveGenerator`.

The final perft results passed all eleven published counts.

## 7. Review

- `Game.java:34` stores the stack of previous special-move states. I checked that every `play()` adds a snapshot and every `undoLastMove()` removes and restores one. I kept this design because perft repeatedly applies and undoes moves.

- `Game.java:191-237` applies a move, updates the state, and restores the state during undo. I checked this by running the original tests and all perft tests. I kept the implementation.

- `MoveGenerator.java:65` generates legal moves using the complete `Game` state instead of only a board and color. This allows castling and en passant to be considered. I checked that all 94 tests pass.

- `MoveGenerator.java:96` generates en-passant moves only when the stored target square and adjacent pawn conditions are correct. Position 3 perft checks this behavior. I kept the implementation.

- `MoveGenerator.java:147` generates castling only when the correct rights exist, the spaces are empty, and the king does not start in, cross, or end in check. Kiwipete checks these conditions. I kept the implementation.

- `Fen.java:13-54` parses the six FEN fields needed by the assignment and passes the side to move, castling rights, and en-passant target into `Game`. I checked it through the perft positions and kept the implementation.

- `Perft.java:12-30` copies the legal-move list before recursively applying moves and always undoes each move. I checked that the full test suite passes repeatedly. I kept the implementation.

## 8. Comparison

I worked alone, so I did not compare against a groupmate's implementation. I compared two possible designs: inferring castling rights from the current board or storing the rights explicitly in `Game`.

I chose explicit state in `Game` because the board cannot show whether a king or rook moved earlier. The same reasoning applies to the en-passant square. Storing both pieces of information directly makes the rules easier to follow and allows `GameState` to restore them during undo.
