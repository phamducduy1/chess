public class Bishop extends Piece {
  public Bishop(int row, int col, boolean isWhite) {
    super(row, col, "res/bishop-" + (isWhite ? "white" : "black") + ".png", isWhite);
  }

  @Override
  public boolean isValidMove(Position to) {
    if(this.getPosition().equals(to)) return false;
    int dx = Math.abs(this.getPosition().getCol() - to.getCol());
    int dy = Math.abs(this.getPosition().getRow() - to.getRow());
    return dx == dy && dx > 0;
  }
}