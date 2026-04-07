import bagel.DrawOptions;
import bagel.Image;
import bagel.util.Point;


/**
 * General Piece class representing a {@link Piece} on the chessboard.
 */
public abstract class Piece {
  public final double iconSizeModifier;
  public final boolean isWhite;
  private final Image icon;
  private Position position;

  public Piece(int row, int col, String iconFilename, boolean isWhite) {
    this.position = new Position(row, col);
    this.icon = new Image(iconFilename);
    this.isWhite = isWhite;
    this.iconSizeModifier = 0.8;
  }

  public boolean requiresClearPath() {
    return true;
  }

  public Position getPosition() {
    return position;
  }

  /**
   * Function to determine if the move is valid, with respect to the moving rules of each piece. This does not check any other
   * condition besides of the validity of the move shape only.
   *
   * @param to coordinate of the destination
   * @return `true` if the move is valid, else `false`
   */
  public abstract boolean isValidMove(Position to);

  /**
   * Determines if the destination position is a valid move shape for this piece. This does not check any other
   * condition besides of the validity of the move shape only.
   *
   * @param to    the position to move to.
   * @param board the 2D array representing the current state of the chessboard, where each element is
   *              a {@link Piece} object or null if the cell is empty.
   * @return true if the move is valid according to the piece's movement rules, false otherwise.
   */
  public boolean isValidMove(Position to, Piece[][] board) {
    return isValidMove(to); // Default implementation delegates to basic validation
  }

  public void draw() {
    Point newPos = CoordinateConverter.toCoordinate(position);
    DrawOptions opts = new DrawOptions();
    opts.setScale(iconSizeModifier * Sizes.get().cellSize / icon.getWidth(),
    iconSizeModifier * Sizes.get().cellSize / icon.getHeight());
    icon.draw(newPos.x, newPos.y, opts);
  }

  public void draw(double x, double y) {
    DrawOptions opts = new DrawOptions();
    opts.setScale(iconSizeModifier * Sizes.get().cellSize / icon.getWidth(),
    iconSizeModifier * Sizes.get().cellSize / icon.getHeight());
    icon.draw(x, y, opts);
  }

  public void draw(Point pos) {
    draw(pos.x, pos.y);
  }
}