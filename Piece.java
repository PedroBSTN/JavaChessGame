public abstract class Piece {

    protected boolean isWhite;
    protected boolean hasMoved;

    public Piece(boolean isWhite) {
        this.isWhite = isWhite;
        this.hasMoved = false;
    }

    public boolean isWhite() {
        return isWhite;
    }

    public boolean hasMoved() {
        return hasMoved;
    }

    public void setMoved(boolean hasMoved) {
        this.hasMoved = hasMoved;
    }

    public abstract String getSymbol();

    public abstract boolean isValidMove(
            int currentRow,
            int currentCol,
            int targetRow,
            int targetCol,
            Board board
    );

    @Override
    public String toString() {
        return getSymbol();
    }
}