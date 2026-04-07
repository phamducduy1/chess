public class Queen extends Piece {
  public Queen(int row, int col, boolean isWhite) {
    super(row, col, "res/queen-" + (isWhite ? "white" : "black") + ".png", isWhite);
  }

  @Override
  public boolean isValidMove(Position to) {
    if(this.getPosition().equals(to)) return false;
    return this.getPosition().getCol() == to.getCol() ||
           this.getPosition().getRow() == to.getRow() ||
           Math.abs(this.getPosition().getCol() - to.getCol()) ==
           Math.abs(this.getPosition().getRow() - to.getRow());
  }
}