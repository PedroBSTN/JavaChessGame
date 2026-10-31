import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Board board = new Board();
        board.setupBoard();

        Scanner scanner = new Scanner(System.in);

        boolean whiteTurn = true;

        while (true) {

            printBoard(board);

            System.out.println();

            if (whiteTurn) {
                System.out.println("VEZ DAS BRANCAS");
            } else {
                System.out.println("VEZ DAS PRETAS");
            }

            System.out.print("Origem (ex: e2): ");
            String origin = scanner.next();

            System.out.print("Destino (ex: e4): ");
            String destination = scanner.next();

            Position from =
                    Position.fromChessNotation(origin);

            Position to =
                    Position.fromChessNotation(destination);

            Piece selected =
                    board.getPiece(
                            from.getRow(),
                            from.getCol()
                    );

            if (selected == null) {

                System.out.println(
                        "Nenhuma peça nessa posição."
                );

                continue;
            }

            if (selected.isWhite() != whiteTurn) {

                System.out.println(
                        "Essa peça não pertence a você."
                );

                continue;
            }

            boolean moved =
                    board.movePiece(
                            from.getRow(),
                            from.getCol(),
                            to.getRow(),
                            to.getCol()
                    );

            if (!moved) {

                System.out.println(
                        "Movimento inválido!"
                );

                continue;
            }

            // Troca o turno
            whiteTurn = !whiteTurn;

            boolean currentPlayer =
                    whiteTurn;

            // XEQUE-MATE

            if (board.isCheckmate(
                    currentPlayer)) {

                printBoard(board);

                System.out.println();
                System.out.println(
                        "XEQUE-MATE!"
                );

                if (currentPlayer) {

                    System.out.println(
                            "PRETAS VENCERAM!"
                    );

                } else {

                    System.out.println(
                            "BRANCAS VENCERAM!"
                    );
                }

                break;
            }

            // AFOGAMENTO

            if (board.isStalemate(
                    currentPlayer)) {

                printBoard(board);

                System.out.println();
                System.out.println(
                        "EMPATE POR AFOGAMENTO!"
                );

                break;
            }

            // XEQUE

            if (board.isKingInCheck(
                    currentPlayer)) {

                System.out.println();

                if (currentPlayer) {

                    System.out.println(
                            "XEQUE NAS BRANCAS!"
                    );

                } else {

                    System.out.println(
                            "XEQUE NAS PRETAS!"
                    );
                }
            }
        }

        scanner.close();
    }

    public static void printBoard(
            Board board) {

        System.out.println();

        for (int row = 0; row < 8; row++) {

            System.out.print(
                    (8 - row) + " "
            );

            for (int col = 0; col < 8; col++) {

                Piece piece =
                        board.getPiece(
                                row,
                                col
                        );

                if (piece == null) {

                    System.out.print(
                            ". "
                    );

                } else {

                    System.out.print(
                            piece.getSymbol()
                                    + " "
                    );
                }
            }

            System.out.println();
        }

        System.out.println(
                "  a b c d e f g h"
        );
    }
}