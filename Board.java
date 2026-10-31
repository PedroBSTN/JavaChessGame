
import java.util.Scanner;

public class Board {

    private int enPassantRow = -1;
    private int enPassantCol = -1;

    private Piece[][] board;

    public Board() {
        board = new Piece[8][8];
    }

    public Piece getPiece(int row, int col) {
        return board[row][col];
    }

    public void placePiece(Piece piece, int row, int col) {
        board[row][col] = piece;
    }

    public boolean isInsideBoard(int row, int col) {
        return row >= 0
                && row < 8
                && col >= 0
                && col < 8;
    }

    public boolean isPathClear(
            int currentRow,
            int currentCol,
            int targetRow,
            int targetCol) {

        int rowStep = Integer.compare(
                targetRow,
                currentRow);

        int colStep = Integer.compare(
                targetCol,
                currentCol);

        int row = currentRow + rowStep;
        int col = currentCol + colStep;

        while (row != targetRow || col != targetCol) {

            if (board[row][col] != null) {
                return false;
            }

            row += rowStep;
            col += colStep;
        }

        return true;
    }

    public Position findKing(boolean white) {

        for (int row = 0; row < 8; row++) {

            for (int col = 0; col < 8; col++) {

                Piece piece = board[row][col];

                if (piece instanceof King
                        && piece.isWhite() == white) {

                    return new Position(row, col);
                }
            }
        }

        return null;
    }

    public boolean isSquareUnderAttack(
            int row,
            int col,
            boolean byWhite) {

        for (int r = 0; r < 8; r++) {

            for (int c = 0; c < 8; c++) {

                Piece attacker = board[r][c];

                if (attacker == null) {
                    continue;
                }

                if (attacker.isWhite() != byWhite) {
                    continue;
                }

                if (attacker.isValidMove(
                        r,
                        c,
                        row,
                        col,
                        this)) {

                    return true;
                }
            }
        }

        return false;
    }

    public boolean isKingInCheck(boolean whiteKing) {

        Position kingPos = findKing(whiteKing);

        if (kingPos == null) {
            return false;
        }

        return isSquareUnderAttack(
                kingPos.getRow(),
                kingPos.getCol(),
                !whiteKing);
    }

    private boolean tryCastle(
            Piece king,
            int row,
            int currentCol,
            int targetCol) {

        if (!(king instanceof King)) {
            return false;
        }

        if (king.hasMoved()) {
            return false;
        }

        // O rei não pode estar em xeque
        if (isKingInCheck(king.isWhite())) {
            return false;
        }

        int rookCol =
                targetCol > currentCol
                        ? 7
                        : 0;

        Piece rook = board[row][rookCol];

        if (!(rook instanceof Rook)) {
            return false;
        }

        if (rook.hasMoved()) {
            return false;
        }

        // Verifica se existem peças entre o rei e a torre
        if (!isPathClear(
                row,
                currentCol,
                row,
                rookCol)) {

            return false;
        }

        int direction =
                targetCol > currentCol
                        ? 1
                        : -1;

        // O rei não pode passar por uma casa atacada
        if (isSquareUnderAttack(
                row,
                currentCol + direction,
                !king.isWhite())) {

            return false;
        }

        // O rei não pode terminar em uma casa atacada
        if (isSquareUnderAttack(
                row,
                currentCol + direction * 2,
                !king.isWhite())) {

            return false;
        }

        return true;
    }

    private void moveCastleRook(
            int row,
            int currentCol,
            int targetCol) {

        int rookCol =
                targetCol > currentCol
                        ? 7
                        : 0;

        int rookTargetCol =
                targetCol > currentCol
                        ? 5
                        : 3;

        Piece rook = board[row][rookCol];

        board[row][rookTargetCol] = rook;
        board[row][rookCol] = null;

        if (rook != null) {
            rook.setMoved(true);
        }
    }

    private void promotePawn(int row, int col) {

        Piece piece = board[row][col];

        if (!(piece instanceof Pawn)) {
            return;
        }

        boolean promote =
                (piece.isWhite() && row == 0)
                || (!piece.isWhite() && row == 7);

        if (!promote) {
            return;
        }

        Scanner scanner = new Scanner(System.in);

        System.out.println();
        System.out.println("PROMOÇÃO DE PEÃO!");
        System.out.println("Q - Rainha");
        System.out.println("R - Torre");
        System.out.println("B - Bispo");
        System.out.println("N - Cavalo");
        System.out.print("Escolha: ");

        String choice =
                scanner.nextLine()
                        .trim()
                        .toUpperCase();

        switch (choice) {

            case "R":
                board[row][col] =
                        new Rook(piece.isWhite());
                break;

            case "B":
                board[row][col] =
                        new Bishop(piece.isWhite());
                break;

            case "N":
                board[row][col] =
                        new Knight(piece.isWhite());
                break;

            case "Q":
            default:
                board[row][col] =
                        new Queen(piece.isWhite());
                break;
        }
    }

    public boolean movePiece(
            int currentRow,
            int currentCol,
            int targetRow,
            int targetCol) {

        // Verifica se as posições estão dentro do tabuleiro
        if (!isInsideBoard(currentRow, currentCol)
                || !isInsideBoard(targetRow, targetCol)) {

            return false;
        }

        Piece piece =
                board[currentRow][currentCol];

        // Não existe peça na posição inicial
        if (piece == null) {
            return false;
        }

        Piece targetPiece =
                board[targetRow][targetCol];

        // Não pode capturar uma peça da mesma cor
        if (targetPiece != null
                && targetPiece.isWhite()
                == piece.isWhite()) {

            return false;
        }

        // Verifica o movimento normal da peça
        if (!piece.isValidMove(
                currentRow,
                currentCol,
                targetRow,
                targetCol,
                this)) {

            return false;
        }

        // Verifica se é roque
        boolean castling =
                piece instanceof King
                && Math.abs(
                        targetCol - currentCol) == 2;

        if (castling) {

            if (!tryCastle(
                    piece,
                    currentRow,
                    currentCol,
                    targetCol)) {

                return false;
            }
        }

        // Verifica en passant
        boolean enPassantCapture =
                piece instanceof Pawn
                && Math.abs(
                        targetCol - currentCol) == 1
                && board[targetRow][targetCol] == null
                && targetRow == enPassantRow
                && targetCol == enPassantCol;

        Piece capturedPiece =
                board[targetRow][targetCol];

        int capturedPawnRow = -1;

        // Remove o peão capturado no en passant
        if (enPassantCapture) {

            capturedPawnRow =
                    piece.isWhite()
                            ? targetRow + 1
                            : targetRow - 1;

            capturedPiece =
                    board[capturedPawnRow][targetCol];

            if (!(capturedPiece instanceof Pawn)) {
                return false;
            }

            board[capturedPawnRow][targetCol] = null;
        }

        // Move a peça
        board[targetRow][targetCol] = piece;
        board[currentRow][currentCol] = null;

        // Move a torre no roque
        if (castling) {

            moveCastleRook(
                    currentRow,
                    currentCol,
                    targetCol);
        }

        // Verifica se o próprio rei ficou em xeque
        boolean kingInCheck =
                isKingInCheck(piece.isWhite());

        if (kingInCheck) {

            // Desfaz o movimento
            board[currentRow][currentCol] = piece;
            board[targetRow][targetCol] = capturedPiece;

            // Desfaz en passant
            if (enPassantCapture) {

                board[capturedPawnRow][targetCol] =
                        capturedPiece;
            }

            // Desfaz roque
            if (castling) {

                int rookOriginalCol =
                        targetCol > currentCol
                                ? 7
                                : 0;

                int rookTargetCol =
                        targetCol > currentCol
                                ? 5
                                : 3;

                Piece rook =
                        board[currentRow][rookTargetCol];

                board[currentRow][rookOriginalCol] =
                        rook;

                board[currentRow][rookTargetCol] =
                        null;

                if (rook != null) {
                    rook.setMoved(false);
                }
            }

            return false;
        }

        // Atualiza o en passant
        clearEnPassant();

        if (piece instanceof Pawn) {

            int rowDifference =
                    Math.abs(
                            targetRow - currentRow);

            if (rowDifference == 2) {

                enPassantRow =
                        (currentRow + targetRow) / 2;

                enPassantCol =
                        currentCol;
            }
        }

        // Marca a peça como movimentada
        piece.setMoved(true);

        // Verifica promoção
        promotePawn(
                targetRow,
                targetCol);

        return true;
    }

    public boolean hasLegalMove(boolean white) {

        for (int fromRow = 0; fromRow < 8; fromRow++) {

            for (int fromCol = 0; fromCol < 8; fromCol++) {

                Piece piece =
                        board[fromRow][fromCol];

                if (piece == null) {
                    continue;
                }

                if (piece.isWhite() != white) {
                    continue;
                }

                for (int toRow = 0; toRow < 8; toRow++) {

                    for (int toCol = 0; toCol < 8; toCol++) {

                        Piece target =
                                board[toRow][toCol];

                        if (target != null
                                && target.isWhite() == white) {

                            continue;
                        }

                        if (!piece.isValidMove(
                                fromRow,
                                fromCol,
                                toRow,
                                toCol,
                                this)) {

                            continue;
                        }

                        Piece captured =
                                board[toRow][toCol];

                        board[toRow][toCol] =
                                piece;

                        board[fromRow][fromCol] =
                                null;

                        boolean check =
                                isKingInCheck(white);

                        board[fromRow][fromCol] =
                                piece;

                        board[toRow][toCol] =
                                captured;

                        if (!check) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean isCheckmate(boolean white) {

        if (!isKingInCheck(white)) {
            return false;
        }

        return !hasLegalMove(white);
    }

    public boolean isStalemate(boolean white) {

        if (isKingInCheck(white)) {
            return false;
        }

        return !hasLegalMove(white);
    }

    public void setupBoard() {

        // Peças pretas
        placePiece(new Rook(false), 0, 0);
        placePiece(new Knight(false), 0, 1);
        placePiece(new Bishop(false), 0, 2);
        placePiece(new Queen(false), 0, 3);
        placePiece(new King(false), 0, 4);
        placePiece(new Bishop(false), 0, 5);
        placePiece(new Knight(false), 0, 6);
        placePiece(new Rook(false), 0, 7);

        for (int i = 0; i < 8; i++) {
            placePiece(
                    new Pawn(false),
                    1,
                    i);
        }

        // Peças brancas
        placePiece(new Rook(true), 7, 0);
        placePiece(new Knight(true), 7, 1);
        placePiece(new Bishop(true), 7, 2);
        placePiece(new Queen(true), 7, 3);
        placePiece(new King(true), 7, 4);
        placePiece(new Bishop(true), 7, 5);
        placePiece(new Knight(true), 7, 6);
        placePiece(new Rook(true), 7, 7);

        for (int i = 0; i < 8; i++) {
            placePiece(
                    new Pawn(true),
                    6,
                    i);
        }
    }

    public int getEnPassantRow() {
        return enPassantRow;
    }

    public int getEnPassantCol() {
        return enPassantCol;
    }

    public void clearEnPassant() {
        enPassantRow = -1;
        enPassantCol = -1;
    }
}
