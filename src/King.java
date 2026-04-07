public class King extends Piece {
  private boolean isFirstMove;

  public King(int row, int col, boolean isWhite) {
    super(row, col, "res/king-" + (isWhite ? "white" : "black") + ".png", isWhite);
    this.isFirstMove = true;
  }

  public boolean isFirstMove() {
    return isFirstMove;
  }

  public void markMoved() {
    isFirstMove = false;
  }

  @Override
  public boolean isValidMove(Position to) {
    int dx = Math.abs(to.getCol() - this.getPosition().getCol());
    int dy = Math.abs(to.getRow() - this.getPosition().getRow());
    return dx <= 1 && dy <= 1 && (dx + dy) > 0;
  }

  @Override
  public boolean isValidMove(Position to, Piece[][] board) {

    int dx = to.getCol() - this.getPosition().getCol();
    if (Math.abs(dx) != 2 || this.getPosition().getRow() != to.getRow())
      return isValidMove(to);
    if (!isFirstMove) return false;

    // dx < 0 means that the castling rook is on the left-hand side (respective to the white player)
    Piece rook = board[to.getRow()][dx < 0 ? 0 : 7];
    if (rook == null) return false;
    if (rook.isWhite != this.isWhite) return false;
    if (rook instanceof Rook) {
      return ((Rook) rook).isFirstMove();
    }
    return false;
  }
}