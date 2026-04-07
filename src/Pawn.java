public class Pawn extends Piece {
  private boolean isFirstMove;
  private boolean movedTwoSpaces;

  public Pawn(int row, int col, boolean isWhite) {
    super(row, col, "res/pawn-" + (isWhite ? "white" : "black") + ".png", isWhite);
    this.isFirstMove = true;
    this.movedTwoSpaces = false;
  }

  public boolean isFirstMove() {
    return isFirstMove;
  }

  public void markMoved(boolean movedTwoSpaces) {
    isFirstMove = false;
    this.movedTwoSpaces = movedTwoSpaces;
  }

  public void resetEnPassant() {
    this.movedTwoSpaces = false;
  }

  @Override
  public boolean isValidMove(Position to) {
    int limit = isFirstMove ? 2 : 1;
    int colorModifier = isWhite ? -1 : 1;
    if (to.getCol() != this.getPosition().getCol())
      return false;
    if (colorModifier * to.getRow() <= colorModifier * this.getPosition().getRow())
      return false;
    return colorModifier * (to.getRow() - this.getPosition().getRow()) <= limit;
  }

  @Override
  public boolean isValidMove(Position to, Piece[][] board) {
    int colorModifier = isWhite ? -1 : 1;
    int rowDiff = to.getRow() - this.getPosition().getRow();
    int colDiff = Math.abs(to.getCol() - this.getPosition().getCol());

    if (colDiff == 0)
      return isValidMove(to) && board[to.getRow()][to.getCol()] == null;

    // Diagonal capture check
    if (colDiff == 1 && colorModifier * rowDiff == 1) {
      Piece target = board[to.getRow()][to.getCol()];
      if (target != null && target.isWhite != this.isWhite)
        return true;

      // En passant check
      return target == null && isEnpassantTarget(to, board);
    }

    return false;
  }

  /**
   * Checks if a given position is a valid target for performing an en passant move.
   * This occurs when an adjacent pawn has moved two spaces forward on its previous move,
   * and the current pawn can capture it by moving diagonally into its position.
   *
   * @param to    the position to which the current pawn attempts to move.
   * @param board the 2D array representing the current state of the chessboard,
   *              where each cell contains a {@link Piece} or is null if empty.
   * @return true if the specified position is a valid en passant target for the current pawn;
   *         false otherwise.
   */
  public boolean isEnpassantTarget(Position to, Piece[][] board) {
    Piece adjacentPiece = board[this.getPosition().getRow()][to.getCol()];
    if (adjacentPiece instanceof Pawn &&
        adjacentPiece.isWhite != this.isWhite &&
        ((Pawn) adjacentPiece).movedTwoSpaces
    )
      return true;
    return false;
  }
}
