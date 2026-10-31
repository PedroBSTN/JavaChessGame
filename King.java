public class King extends Piece {

    public King(boolean isWhite) {
        super(isWhite);
    }

    @Override
    public String getSymbol() {
        return isWhite ? "K" : "k";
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

        // movimento normal
        if (rowDiff <= 1
                && colDiff <= 1
                && (rowDiff != 0 || colDiff != 0)) {

            return true;
        }

        // roque
        if (rowDiff == 0
                && colDiff == 2
                && !hasMoved()) {

            return true;
        }

        return false;
    }
}