public class Pawn extends Piece {

    public Pawn(boolean isWhite) {
        super(isWhite);
    }

    @Override
    public String getSymbol() {
        return isWhite ? "P" : "p";
    }

    @Override
    public boolean isValidMove(
            int currentRow,
            int currentCol,
            int targetRow,
            int targetCol,
            Board board) {

        int direction = isWhite ? -1 : 1;

        Piece targetPiece =
                board.getPiece(
                        targetRow,
                        targetCol);

        // Avançar 1 casa
        if (targetCol == currentCol
                && targetRow == currentRow + direction
                && targetPiece == null) {

            return true;
        }

        // Avançar 2 casas na primeira jogada
        if (targetCol == currentCol
                && targetPiece == null) {

            if (isWhite
                    && currentRow == 6
                    && targetRow == 4
                    && board.getPiece(
                            5,
                            currentCol) == null) {

                return true;
            }

            if (!isWhite
                    && currentRow == 1
                    && targetRow == 3
                    && board.getPiece(
                            2,
                            currentCol) == null) {

                return true;
            }
        }

        // Captura normal
        if (Math.abs(
                targetCol - currentCol) == 1
                && targetRow ==
                currentRow + direction
                && targetPiece != null
                && targetPiece.isWhite()
                != isWhite) {

            return true;
        }

        // En Passant
        if (Math.abs(
                targetCol - currentCol) == 1
                && targetRow ==
                currentRow + direction
                && targetRow ==
                board.getEnPassantRow()
                && targetCol ==
                board.getEnPassantCol()) {

            return true;
        }

        return false;
    }
}