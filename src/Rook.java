public class Rook extends Piece {
  private boolean isFirstMove;

  public Rook(int row, int col, boolean isWhite) {
    super(row, col, "res/rook-" + (isWhite ? "white" : "black") + ".png", isWhite);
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
    if(this.getPosition().equals(to)) return false;
    int dx = this.getPosition().getCol() - to.getCol();
    int dy = this.getPosition().getRow() - to.getRow();
    return dy == 0|| dx == 0;
  }
}
