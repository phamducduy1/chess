public class Knight extends Piece {
  public Knight(int row, int col, boolean isWhite) {
    super(row, col, "res/knight-" + (isWhite ? "white" : "black") + ".png", isWhite);
  }

  @Override
  public boolean requiresClearPath() {
    return false;
  }

  @Override
  public boolean isValidMove(Position to) {
    int dx = Math.abs(this.getPosition().getCol() - to.getCol());
    int dy = Math.abs(this.getPosition().getRow() - to.getRow());
    return (dx == 1 && dy == 2) || (dx == 2 && dy == 1);
  }
}