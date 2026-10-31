public class Queen extends Piece {

    public Queen(boolean isWhite) {
        super(isWhite);
    }

    @Override
    public String getSymbol() {
        return isWhite ? "Q" : "q";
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

        boolean rookMove =
                currentRow == targetRow
                || currentCol == targetCol;

        boolean bishopMove =
                rowDiff == colDiff;

        if (!rookMove && !bishopMove) {
            return false;
        }

        return board.isPathClear(
                currentRow,
                currentCol,
                targetRow,
                targetCol);
    }
}