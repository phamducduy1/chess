import java.util.ArrayList;
import java.util.List;

enum PromotionType {
  QUEEN, ROOK, BISHOP, KNIGHT
}

enum MoveResult {
  ILLEGAL,
  NORMAL,
  PROMOTION_REQUIRED,
  CHECK,
  CHECKMATE,
  STALEMATE
}

public class Board {

  private Piece[][] chessBoard;
  private King whiteKing;
  private King blackKing;
  private List<Piece> whitePieces;
  private List<Piece> blackPieces;
  private boolean isWhiteMove;

  public Board() {
    this.chessBoard = new Piece[8][8];
    setupPieces();
    whitePieces = new ArrayList<>();
    blackPieces = new ArrayList<>();
    for (int row = 0; row < 8; row++) {
      for (int col = 0; col < 8; col++) {
        if (chessBoard[row][col] == null) continue;
        if (row < 4) blackPieces.add(chessBoard[row][col]);
        else whitePieces.add(chessBoard[row][col]);
      }
    }
    this.isWhiteMove = true;
  }

  public Piece getPiece(int row, int col) {
    return chessBoard[row][col];
  }

  public Piece getPiece(Position position) {
    return getPiece(position.getRow(), position.getCol());
  }

  private void setupPieces() {

    // Pawns
    for (int col = 0; col < 8; col++) {
      chessBoard[1][col] = new Pawn(1, col, false);  // Fixed: (row, col)
      chessBoard[6][col] = new Pawn(6, col, true);
    }

    // Rooks
    chessBoard[0][0] = new Rook(0, 0, false);
    chessBoard[0][7] = new Rook(0, 7, false);  // Fixed
    chessBoard[7][0] = new Rook(7, 0, true);   // Fixed
    chessBoard[7][7] = new Rook(7, 7, true);

    // Knights
    chessBoard[0][1] = new Knight(0, 1, false);  // Fixed
    chessBoard[0][6] = new Knight(0, 6, false);  // Fixed
    chessBoard[7][1] = new Knight(7, 1, true);   // Fixed
    chessBoard[7][6] = new Knight(7, 6, true);   // Fixed

    // Bishops
    chessBoard[0][2] = new Bishop(0, 2, false);  // Fixed
    chessBoard[0][5] = new Bishop(0, 5, false);  // Fixed
    chessBoard[7][2] = new Bishop(7, 2, true);   // Fixed
    chessBoard[7][5] = new Bishop(7, 5, true);   // Fixed

    // Queens
    chessBoard[0][3] = new Queen(0, 3, false);   // Fixed
    chessBoard[7][3] = new Queen(7, 3, true);    // Fixed

    // Kings
    blackKing = new King(0, 4, false);           // Fixed
    chessBoard[0][4] = blackKing;
    whiteKing = new King(7, 4, true);            // Fixed
    chessBoard[7][4] = whiteKing;
  }

  /**
   * Moves a chess piece from a source position to a destination position if the move is valid.
   *
   * @param from the starting position of the piece to be moved
   * @param to   the destination position of the piece
   * @return {@code true} if the move is successfully completed, {@code false} otherwise
   */
  public MoveResult movePiece(Position from, Position to) {
    if (from == null || to == null) return MoveResult.ILLEGAL;
    if (from.notInBound() || to.notInBound()) return MoveResult.ILLEGAL;
    if (chessBoard[from.getRow()][from.getCol()] == null) return MoveResult.ILLEGAL;
    if (chessBoard[from.getRow()][from.getCol()].isWhite != this.isWhiteMove) return MoveResult.ILLEGAL;

    boolean isEnPassantCapture = false;
    MoveResult returnType = MoveResult.NORMAL;
    Piece moving = chessBoard[from.getRow()][from.getCol()];
    Position capturePos = to;

    if (moving instanceof Pawn) {
      if (((Pawn) moving).isEnpassantTarget(to, chessBoard)) {
        isEnPassantCapture = true;
        capturePos = new Position(from.getRow(), to.getCol());
      }
    }

    if (chessBoard[capturePos.getRow()][capturePos.getCol()] == null) {
      if (!isValidMove(moving, from, to, capturePos)) return MoveResult.ILLEGAL;
    } else {
      if (!isValidMove(moving, from, to, capturePos)) return MoveResult.ILLEGAL;
    }

    // Reset all en passant for the same color side
    List<Piece> sameSidePieces = moving.isWhite ? whitePieces : blackPieces;
    for (Piece p : sameSidePieces) {
      if (p instanceof Pawn) {
        ((Pawn) p).resetEnPassant();
      }
    }

    Piece target = chessBoard[to.getRow()][to.getCol()];

    if (moving instanceof Pawn) {
      ((Pawn) moving).markMoved(Math.abs(from.getRow() - to.getRow()) == 2);
      if (isEnPassantCapture) {
        target = chessBoard[from.getRow()][to.getCol()];
      }
    }
    if (moving instanceof King) {
      ((King) moving).markMoved();
      int dx = from.getCol() - to.getCol();
      if (Math.abs(dx) == 2) {
        int rookCol = dx > 0 ? 0 : 7;
        int newRookDir = dx > 0 ? 1 : -1;

        chessBoard[to.getRow()][to.getCol() + newRookDir] = chessBoard[to.getRow()][rookCol];
        chessBoard[to.getRow()][rookCol] = null;
        chessBoard[to.getRow()][to.getCol() + newRookDir].getPosition().setPosition(to.getRow(), to.getCol() + newRookDir);
        ((Rook) chessBoard[to.getRow()][to.getCol() + newRookDir]).markMoved();
      }
    }
    if (moving instanceof Rook) {
      ((Rook) moving).markMoved();
    }

    if (target != null) {
      removePiece(target);
    }

    chessBoard[to.getRow()][to.getCol()] = moving;
    chessBoard[from.getRow()][from.getCol()] = null;
    if (isEnPassantCapture) {
      chessBoard[from.getRow()][to.getCol()] = null;
    }
    moving.getPosition().setPosition(to);


    if (moving instanceof Pawn) {
      if ((moving.isWhite && to.getRow() == 0) || (!moving.isWhite && to.getRow() == 7))
        returnType = MoveResult.PROMOTION_REQUIRED;
    }
    isWhiteMove = !isWhiteMove;
    return returnType;
  }

  /**
   * Remove a piece from the current piece list
   *
   * @param piece the piece needed to be removed
   */
  private void removePiece(Piece piece) {
    if (piece.isWhite) {
      whitePieces.remove(piece);
    } else {
      blackPieces.remove(piece);
    }
  }

  /**
   * Add a piece to the current piece list
   *
   * @param piece the piece needed to be added
   */
  private void addPiece(Piece piece) {
    if (piece.isWhite) {
      whitePieces.add(piece);
    } else {
      blackPieces.add(piece);
    }
  }

  /**
   * Check the validity of the move made by a {@code  piece}. The move must NOT contain a capture
   *
   * @param piece the piece that needed to be checked
   * @param from  starting position of the piece
   * @param to    ending position of the piece
   * @return {@code true} if the move is valid, {@code false} otherwise
   */
  public boolean isValidMove(Piece piece, Position from, Position to, Position capturePos) {
    if (from.notInBound() || to.notInBound() || capturePos.notInBound()) return false;
    // Check if move is valid for the piece
    if (piece instanceof Pawn) {
      if (!piece.isValidMove(to, chessBoard)) return false;
      if (!to.equals(capturePos) && chessBoard[to.getRow()][to.getCol()] != null)
        return false;
    } else if (piece instanceof King) {
      if (!piece.isValidMove(to, chessBoard)) return false;
      // If this is a castle move
      if (Math.abs(from.getCol() - to.getCol()) == 2) {
        if (isCheckedAfterMove(piece, from, from)) return false;
        int direction = Integer.compare(to.getCol() - from.getCol(), 0);
        if (isCheckedAfterMove(piece, from, new Position(from.getRow(), from.getCol() + direction))) return false;
        if (!isClearPath(from, new Position(from.getRow(), direction < 0 ? 0 : 7))) return false;
      }
    } else if (!piece.isValidMove(to)) return false;

    if (piece.requiresClearPath() && !isClearPath(from, to)) return false;

    if (isSameColor(from, to)) return false;

    // Check for checked situation after move
    if (chessBoard[capturePos.getRow()][capturePos.getCol()] == null) {
      if (isCheckedAfterMove(piece, from, to)) return false;
    } else {
      if (isCheckedAfterMove(piece, from, to, capturePos)) return false;
    }
    return true;
  }

  /***
   * Check if there is a clear path, vertical, horizontal, or diagonally between the 2 points.
   *
   * @param from starting position of the path
   * @param to   ending position of the path
   * @return {@code true} if there is a clear path with no pieces from the start to the end, {@code false} otherwise
   */
  private boolean isClearPath(Position from, Position to) {
    if (from.notInBound() || to.notInBound()) return false;
    int rowSign = Integer.compare(to.getRow() - from.getRow(), 0);
    int colSign = Integer.compare(to.getCol() - from.getCol(), 0);

    int desRow = from.getRow();
    int desCol = from.getCol();
    while (desRow != to.getRow() || desCol != to.getCol()) {
      desRow += rowSign;
      desCol += colSign;
      if (desRow == to.getRow() && desCol == to.getCol()) break;
      if (chessBoard[desRow][desCol] != null) return false;
    }

    return true;
  }

  /**
   * Check if a piece is the same color with one particular piece
   *
   * @param from position of the base piece to compare another piece to
   * @param to   position of the other piece
   * @return {@code true} if the other piece is the same color as the base piece, {@code false} otherwise
   */
  private boolean isSameColor(Position from, Position to) {
    if (chessBoard[to.getRow()][to.getCol()] == null) return false;
    return chessBoard[from.getRow()][from.getCol()].isWhite == chessBoard[to.getRow()][to.getCol()].isWhite;
  }

  /**
   * Check if there is a {@code checked} situation for the same color side
   * after the move is made. The move must NOT contain a capture.
   *
   * @param piece the piece that is going to make the move
   * @param from  original position of hte piece
   * @param to    destination position of the piece
   * @return {@code true} if there is a {@code checked} situation after the move is made, {@code false} otherwise
   */
  private boolean isCheckedAfterMove(Piece piece, Position from, Position to) {

    Piece temp = chessBoard[to.getRow()][to.getCol()];
    // Temporary set up the board after the move to check if the king is checked
    chessBoard[to.getRow()][to.getCol()] = piece;
    chessBoard[from.getRow()][from.getCol()] = null;
    piece.getPosition().setPosition(to);

    Position kingPos = piece.isWhite ? whiteKing.getPosition() : blackKing.getPosition();
    List<Piece> pieceList = piece.isWhite ? blackPieces : whitePieces;
    boolean res = false;
    for (Piece newPiece : pieceList) {
      if (newPiece instanceof Pawn) {
        if (!canPawnAttack((Pawn) newPiece, kingPos)) continue;
      } else {
        if (!newPiece.isValidMove(kingPos)) continue;
        if (newPiece.requiresClearPath() && !isClearPath(newPiece.getPosition(), kingPos)) continue;
      }
      res = true;
      break;
    }

    chessBoard[from.getRow()][from.getCol()] = piece;
    chessBoard[to.getRow()][to.getCol()] = temp;
    piece.getPosition().setPosition(from);

    return res;
  }

  /**
   * Check if there is a {@code checked} situation for the same color side
   * after the move is made. The move must contain a capture
   *
   * @param piece the piece that is going to make the move
   * @param from  original position of hte piece
   * @param to    destination position of the piece
   * @return {@code true} if there is a {@code checked} situation after the move is made, {@code false} otherwise
   */
  private boolean isCheckedAfterMove(Piece piece, Position from, Position to, Position capturePos) {
    Piece capturedPiece = chessBoard[capturePos.getRow()][capturePos.getCol()];
    chessBoard[capturePos.getRow()][capturePos.getCol()] = null;
    removePiece(capturedPiece);

    Piece temp = chessBoard[to.getRow()][to.getCol()];
    // Temporary set up the board after the move to check if the king is checked
    chessBoard[to.getRow()][to.getCol()] = piece;
    chessBoard[from.getRow()][from.getCol()] = null;
    piece.getPosition().setPosition(to);

    Position kingPos = piece.isWhite ? whiteKing.getPosition() : blackKing.getPosition();
    List<Piece> pieceList = piece.isWhite ? blackPieces : whitePieces;
    boolean res = false;
    for (Piece newPiece : pieceList) {
      if (newPiece instanceof Pawn) {
        if (!canPawnAttack((Pawn) newPiece, kingPos)) continue;
      } else {
        if (!newPiece.isValidMove(kingPos)) continue;
        if (newPiece.requiresClearPath() && !isClearPath(newPiece.getPosition(), kingPos)) continue;
      }
      res = true;
      break;
    }

    chessBoard[from.getRow()][from.getCol()] = piece;
    chessBoard[to.getRow()][to.getCol()] = temp;
    piece.getPosition().setPosition(from);

    addPiece(capturedPiece);

    chessBoard[capturePos.getRow()][capturePos.getCol()] = capturedPiece;

    return res;
  }

  /**
   * Check if the pawn can attack at the target
   *
   * @param pawn   the pawn that needed to be checked
   * @param target the position of the target
   * @return {@code true} if the pawn is able to attack the target, {@code false} otherwise
   */
  private boolean canPawnAttack(Pawn pawn, Position target) {
    int colorModifier = pawn.isWhite ? -1 : 1;
    int rowDiff = target.getRow() - pawn.getPosition().getRow();
    int colDiff = Math.abs(target.getCol() - pawn.getPosition().getCol());
    return colDiff == 1 && colorModifier * rowDiff == 1;
  }

  /**
   * Promote a pawn, when reaching its respective destination, to a desired target piece
   *
   * @param pawn the pawn that is going to be promoted
   * @param type the target promotion piece type
   */
  public void promotePawn(Pawn pawn, PromotionType type) {
    Position pos = pawn.getPosition();
    removePiece(pawn);
    Piece newPiece = getPromotedPiece(pawn, pos.getRow(), pos.getCol(), type);

    chessBoard[pos.getRow()][pos.getCol()] = newPiece;
    addPiece(newPiece);
  }

  /**
   * Create a new instance of the desired promoted piece
   *
   * @param pawn the pawn that is going to be promoted
   * @param row  the row-position of the piece
   * @param col  the column-position of the piece
   * @param type the target promotion piece type
   * @return a new instance of {@link Piece} corresponded to the request
   */
  private Piece getPromotedPiece(Pawn pawn, int row, int col, PromotionType type) {
    switch (type) {
      case QUEEN:
        return new Queen(row, col, pawn.isWhite);
      case BISHOP:
        return new Bishop(row, col, pawn.isWhite);
      case KNIGHT:
        return new Knight(row, col, pawn.isWhite);
      case ROOK:
        return new Rook(row, col, pawn.isWhite);
      default:
        throw new IllegalArgumentException();
    }
  }
}