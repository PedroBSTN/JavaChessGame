public class Rook extends Piece {

    public Rook(boolean isWhite) {
        super(isWhite);
    }

    @Override
    public String getSymbol() {
        return isWhite ? "R" : "r";
    }

    @Override
    public boolean isValidMove(
            int currentRow,
            int currentCol,
            int targetRow,
            int targetCol,
            Board board) {

        boolean validShape =
                currentRow == targetRow
                || currentCol == targetCol;

        if (!validShape) {
            return false;
        }

        return board.isPathClear(
                currentRow,
                currentCol,
                targetRow,
                targetCol);
    }
}