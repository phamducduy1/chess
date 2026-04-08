import bagel.*;
import bagel.util.Colour;
import bagel.util.Point;

public class App extends AbstractGame {
  private static final double modifier = 0.8;
  private Board board;
  private Point mousePos;
  private Position dragging;
  private boolean isPromotionRequired;
  private Pawn pendingPromotion;
  private PromotionUI promotionUI;

  public App(int width, int height) {
    // Initialise the chess board of size 128 * 8
    super(width, height, "Chess");
    this.board = new Board();
    mousePos = new Point();
    dragging = null;
    isPromotionRequired = false;
  }

  public static void main(String[] args) {
    Sizes.init(modifier);
    App game = new App(Sizes.get().width, Sizes.get().height);
    game.run();
  }

  private void renderBoard() {
    Colour navy = new Colour(0.1, 0.2, 0.3);
    double cellSize = Sizes.get().cellSize;
    for (int i = 0; i < 8; i++) {
      for (int j = 0; j < 8; j++) {
        Point topLeft = new Point(cellSize * i, cellSize * j);
        Drawing.drawRectangle(topLeft, cellSize, cellSize, (i + j) % 2 == 0 ? Colour.WHITE : navy);
      }
    }
  }

  private void renderPieces() {
    for (int i = 0; i < 8; i++) {
      for (int j = 0; j < 8; j++) {
        Piece newPiece = board.getPiece(i, j);
        if (newPiece == null) continue;
        if (!newPiece.getPosition().equals(dragging))
          newPiece.draw();
        else newPiece.draw(mousePos.x, mousePos.y);
      }
    }
  }


  private void renderPromotionChoice() {
    promotionUI.render(mousePos);
  }

  private void render() {
    renderBoard();
    renderPieces();
    if (isPromotionRequired) renderPromotionChoice();
  }

  @Override
  public void update(Input input) {
    mousePos = input.getMousePosition();
    if (input.isDown(Keys.ESCAPE))
      Window.close();

    if (isPromotionRequired) {
      // Block all board interaction until the player picks a piece
      if (input.isDown(MouseButtons.LEFT)) {
        PromotionType choice = promotionUI.getClickedChoice(mousePos);
        if (choice != null) {
          board.promotePawn(pendingPromotion, choice);
          pendingPromotion = null;
          promotionUI = null;
          isPromotionRequired = false;
        }
      }
      render();
      return;
    }

    if (input.isDown(MouseButtons.LEFT) && dragging == null) {
      Position pos = CoordinateConverter.toBoard(mousePos);
      if (board.getPiece(pos) != null)
        dragging = pos;
    }
    if (input.isUp(MouseButtons.LEFT) && dragging != null) {
      Position pos = CoordinateConverter.toBoard(mousePos);
      MoveResult result = board.movePiece(dragging, pos);
      if (result == MoveResult.PROMOTION_REQUIRED) {
        pendingPromotion = (Pawn) board.getPiece(pos);
        promotionUI = new PromotionUI(pendingPromotion.isWhite);
        isPromotionRequired = true;
      }
      dragging = null;
    }

    render();
  }
}