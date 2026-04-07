import bagel.*;
import bagel.util.Colour;
import bagel.util.Point;

public class App extends AbstractGame {
  private Board board;
  private static double modifier = 0.8;
  private Point mousePos;
  private Position dragging;

  public App(int width, int height) {
    // Initialise the chess board of size 128 * 8
    super(width, height, "Chess");
    this.board = new Board();
    mousePos = new Point();
    dragging = null;
  }

  public static void main(String[] args) {
    Sizes.init(modifier);
    App game = new App(Sizes.get().width, Sizes.get().height);
    game.run();
  }

  private void render() {
    Colour navy = new Colour(0.1, 0.2, 0.3);
    double cellSize = Sizes.get().cellSize;
    for (int i = 0; i < 8; i++) {
      for (int j = 0; j < 8; j++) {
        Point topLeft = new Point(cellSize * i, cellSize * j);
        Drawing.drawRectangle(topLeft, cellSize, cellSize, (i + j) % 2 == 0 ? Colour.WHITE : navy);
      }
    }
    for(int i = 0; i < 8; i++) {
      for(int j = 0; j <8; j++) {
        Piece newPiece = board.getPiece(i, j);
        if(newPiece == null) continue;
        if(!newPiece.getPosition().equals(dragging))
          newPiece.draw();
        else newPiece.draw(mousePos.x, mousePos.y);
      }
    }

    Font font = new Font("res/conformable.otf", 32);

    DrawOptions opts = new DrawOptions();
    opts.setBlendColour(Colour.RED);
    font.drawString(mousePos.toString(), 300, 300, opts);
  }

  @Override
  public void update(Input input) {
    mousePos = input.getMousePosition();
    if(input.isDown(Keys.ESCAPE))
      Window.close();
    if(input.isDown(MouseButtons.LEFT)) {
      if(dragging == null) dragging = CoordinateConverter.toBoard(mousePos);
    }
    if(input.isUp(MouseButtons.LEFT)) {
      Position translatedPosition = CoordinateConverter.toBoard(mousePos);
      board.movePiece(dragging, translatedPosition);
      dragging = null;
    }

    render();
  }
}