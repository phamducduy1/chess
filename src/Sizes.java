public class Sizes {
  private static Sizes instance;
  public final int width;
  public final int height;
  public final int cellSize;

  public Sizes(double modifier) {
    cellSize = (int) (modifier * 128);
    width = cellSize * 8;
    height = cellSize * 8;
  }

  public static void init(double modifier) {
    instance = new Sizes(modifier);

  }

  public static Sizes get() {
    return instance;
  }

}