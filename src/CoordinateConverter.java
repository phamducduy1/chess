import bagel.util.Point;

/**
 * General coordinate converter class, that converts coordinate from board to screen and vice versa.
 * Conversion from (row, col) to (y, x) and vice versa: (x, y) to (col, row);
 */
public class CoordinateConverter {

  public static Position toBoard(Point coordinate) {
    int row = Math.max(Math.min((int) coordinate.y, Sizes.get().height - 1), 0) / Sizes.get().cellSize;
    int col = Math.max(Math.min((int) coordinate.x, Sizes.get().width - 1), 0) / Sizes.get().cellSize;
    return new Position(row, col);
  }

  public static Point toCoordinate(Position pos) {
    double x = pos.getCol() * Sizes.get().cellSize + Sizes.get().cellSize / 2;
    double y = pos.getRow() * Sizes.get().cellSize + Sizes.get().cellSize / 2;
    return new Point(x, y);
  }
}