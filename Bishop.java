public class Bishop extends Piece {

    public Bishop(boolean isWhite) {
        super(isWhite);
    }

    @Override
    public String getSymbol() {
        return isWhite ? "B" : "b";
    }

    @Override
public boolean isValidMove(
        int currentRow,
        int currentCol,
        int targetRow,
        int targetCol,
        Board board) {

    int rowDiff = Math.abs(targetRow - currentRow);
    int colDiff = Math.abs(targetCol - currentCol);

    if (rowDiff != colDiff) {
        return false;
    }

    return board.isPathClear(
            currentRow,
            currentCol,
            targetRow,
            targetCol);

    }
}