/**
 * Class that records and manages the position of a chess piece on board, in the 8x8 grid
 */
public class Position {
  private int row;
  private int col;

  public Position(int row, int col) {
    this.row = row;
    this.col = col;
  }

  public void setPosition(int row, int col) {
    this.row = row;
    this.col = col;
  }

  public void setPosition(Position position) {
    this.row = position.row;
    this.col = position.col;
  }

  public int getRow() {
    return row;
  }

  public int getCol() {
    return col;
  }

  public int distance(Position position) {
    return Math.abs(row - position.row) + Math.abs(col - position.col);
  }

  public boolean notInBound() {
    return row >= 8 || row < 0 || col >= 8 || col < 0;
  }

  @Override
  public String toString() {
    return "row: " + row + ", col: " + col;
  }

  @Override
  public boolean equals(Object obj) {
    if(this == obj) return true;
    if(obj == null) return false;
    if(getClass() != obj.getClass()) return false;
    Position coord = (Position) obj;
    return coord.row == row && coord.col == col;
  }

  @Override
  public int hashCode() {
    return row * 8 + col;
  }
}