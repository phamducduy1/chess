import bagel.Drawing;
import bagel.Image;
import bagel.DrawOptions;
import bagel.util.Colour;
import bagel.util.Point;

/**
 * Renders a promotion choice popup and detects which piece the player clicked.
 * The popup shows 4 piece icons (Queen, Rook, Bishop, Knight) centered on screen.
 */
public class PromotionUI {
    private static final PromotionType[] CHOICES = {
        PromotionType.QUEEN, PromotionType.ROOK, PromotionType.BISHOP, PromotionType.KNIGHT
    };
    private static final Colour OVERLAY   = new Colour(0, 0, 0, 0.5);
    private static final Colour BG        = new Colour(0.95, 0.90, 0.75);
    private static final Colour HIGHLIGHT = new Colour(0.8, 0.75, 0.4);

    private final Image[] icons = new Image[4];
    private final double cellSize;
    // popup geometry (computed once)
    private final double popupW;
    private final double popupH;
    private final double popupX; // top-left x
    private final double popupY; // top-left y

    public PromotionUI(boolean isWhite) {
        cellSize = Sizes.get().cellSize;
        String color = isWhite ? "white" : "black";
        icons[0] = new Image("res/queen-"  + color + ".png");
        icons[1] = new Image("res/rook-"   + color + ".png");
        icons[2] = new Image("res/bishop-" + color + ".png");
        icons[3] = new Image("res/knight-" + color + ".png");

        double padding = cellSize * 0.2;
        popupW = 4 * cellSize + 5 * padding;
        popupH = cellSize + 2 * padding;
        popupX = (Sizes.get().width  - popupW) / 2.0;
        popupY = (Sizes.get().height - popupH) / 2.0;
    }

    /** Draw a semi-transparent overlay then the popup with piece icons. */
    public void render(Point mousePos) {
        // dim the board
        Drawing.drawRectangle(
            new Point(0, 0),
            Sizes.get().width, Sizes.get().height,
            OVERLAY
        );

        // popup background
        Drawing.drawRectangle(new Point(popupX, popupY), popupW, popupH, BG);

        double padding = cellSize * 0.2;
        for (int i = 0; i < 4; i++) {
            double slotX = popupX + padding + i * (cellSize + padding);
            double slotY = popupY + padding;

            // highlight hovered slot
            if (isHovered(i, mousePos)) {
                Drawing.drawRectangle(new Point(slotX, slotY), cellSize, cellSize, HIGHLIGHT);
            }

            // draw piece icon centered in slot
            DrawOptions opts = new DrawOptions();
            double scale = 0.8 * cellSize / icons[i].getWidth();
            opts.setScale(scale, scale);
            icons[i].draw(slotX + cellSize / 2.0, slotY + cellSize / 2.0, opts);
        }
    }

    /**
     * Returns the PromotionType the player clicked, or null if the click missed the popup.
     */
    public PromotionType getClickedChoice(Point mousePos) {
        for (int i = 0; i < 4; i++) {
            if (isHovered(i, mousePos)) return CHOICES[i];
        }
        return null;
    }

    private boolean isHovered(int index, Point mouse) {
        double padding = cellSize * 0.2;
        double slotX = popupX + padding + index * (cellSize + padding);
        double slotY = popupY + padding;
        return mouse.x >= slotX && mouse.x <= slotX + cellSize
            && mouse.y >= slotY && mouse.y <= slotY + cellSize;
    }
}
