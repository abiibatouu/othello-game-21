package fr.univ_amu;

import fr.univ_amu.m1info.CellState;

public class GameLogic {

    // État du jeu
    private final IBoardState board;
    private boolean gameStarted;
    private CellState currentPlayer;

    // Directions pour parcourir le plateau
    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},  // Nord-Ouest, Nord, Nord-Est
            {0, -1},           {0, 1},   // Ouest, Est
            {1, -1},  {1, 0},  {1, 1}    // Sud-Ouest, Sud, Sud-Est
    };


    public GameLogic(IBoardState board) {
        this.board = board;
        this.gameStarted = false;
        this.currentPlayer = CellState.BLACK; // Noir commence toujours
    }


    public void startGame() {
        gameStarted = true;
        currentPlayer = CellState.BLACK;
        board.reset();
        board.initialConfiguration();

        updatePlayableCells();

        System.out.println("=== GAME STARTED DEBUG ===");
        System.out.println("Game started: " + gameStarted);
        System.out.println("Current player: " + currentPlayer);
        System.out.println("Board size: " + board.getBoardSize());
    }


    public boolean isGameStarted() {
        return gameStarted;
    }


    public CellState getCurrentPlayer() {
        return currentPlayer;
    }

    public IBoardState getBoard() {
        return board;
    }


    public void stopGame() {
        gameStarted = false;
    }

    public void resetGame() {
        gameStarted = false;
        currentPlayer = CellState.BLACK;
        board.reset();
    }


    public boolean isValidMove(int row, int col, CellState player) {
        // Vérification des limites du plateau
        if (row < 0 || row >= board.getBoardSize() || col < 0 || col >= board.getBoardSize()) {
            return false;
        }

        // La case doit être vide OU marquée comme jouable pour ce joueur
        CellState cellState = board.cellStateAt(row, col);
        if (!board.isEmpty(row, col) &&
                !((player == CellState.BLACK && cellState == CellState.MAYBEBLACK) ||
                        (player == CellState.WHITE && cellState == CellState.MAYBEWHITE))) {
            return false;
        }

        for (int[] direction : DIRECTIONS) {
            if (wouldCapture(row, col, direction[0], direction[1], player)) {
                return true;
            }
        }

        return false;
    }


    private boolean wouldCapture(int row, int col, int deltaRow, int deltaCol, CellState player) {
        int currentRow = row + deltaRow;
        int currentCol = col + deltaCol;

        // Vérifier que nous ne sortons pas du plateau immédiatement
        if (currentRow < 0 || currentRow >= board.getBoardSize() ||
                currentCol < 0 || currentCol >= board.getBoardSize()) {
            return false;
        }

        // PIÈGE #2 : Vérifier que la PREMIÈRE case adjacente est STRICTEMENT adverse
        CellState firstCell = board.cellStateAt(currentRow, currentCol);
        if (!((player == CellState.BLACK && firstCell == CellState.WHITE) ||
                (player == CellState.WHITE && firstCell == CellState.BLACK))) {
            return false; // Première case pas adverse = direction invalide
        }

        // Maintenant parcourir dans la direction pour trouver un pion allié
        // (Premier pion adverse déjà confirmé ci-dessus)
        currentRow += deltaRow;
        currentCol += deltaCol;

        while (currentRow >= 0 && currentRow < board.getBoardSize() &&
                currentCol >= 0 && currentCol < board.getBoardSize()) {

            CellState currentCell = board.cellStateAt(currentRow, currentCol);

            // Case vide : pas de capture possible dans cette direction
            if (currentCell == CellState.EMPTY ||
                    currentCell == CellState.MAYBEBLACK ||
                    currentCell == CellState.MAYBEWHITE) {
                return false;
            }

            // Pion adverse trouvé (on continue)
            if ((player == CellState.BLACK && currentCell == CellState.WHITE) ||
                    (player == CellState.WHITE && currentCell == CellState.BLACK)) {
                // On continue
            }
            // Pion du même joueur trouvé (fin de la chaîne)
            else if (currentCell == player) {
                // PIÈGE #3 : On peut capturer car foundOpponent est déjà true
                return true;
            }

            currentRow += deltaRow;
            currentCol += deltaCol;
        }

        // PIÈGE #3 : Sorti du plateau sans trouver de pion allié = pas de capture
        return false;
    }

    public void updatePlayableCells() {
        board.markAllPlayableAsEmpty();

        for (int row = 0; row < board.getBoardSize(); row++) {
            for (int col = 0; col < board.getBoardSize(); col++) {
                if (isValidMove(row, col, currentPlayer)) {
                    // Marquer la case comme jouable pour le joueur actuel
                    if (currentPlayer == CellState.BLACK) {
                        board.markAsPlayableBlack(row, col);
                    } else {
                        board.markAsPlayableWhite(row, col);
                    }
                }
            }
        }
    }
    private boolean hasAnyValidMove(CellState player) {
        for (int row = 0; row < board.getBoardSize(); row++) {
            for (int col = 0; col < board.getBoardSize(); col++) {
                if (isValidMove(row, col, player)) {
                    return true;
                }
            }
        }
        return false;
    }



    public boolean playMove(int row, int col) {
        System.out.println("=== PLAY MOVE ATTEMPT ===");
        System.out.println("Position: (" + row + ", " + col + ")");
        System.out.println("Current player: " + currentPlayer);
        System.out.println("Game started: " + gameStarted);

        // Partie non démarrée
        if (!gameStarted) {
            return false;
        }

        // 20B : vérifier que le coup est valide AVANT de le jouer
        boolean valid = isValidMove(row, col, currentPlayer);
        System.out.println("Move valid: " + valid);
        if (!valid) {
            return false;
        }

        // 20B : poser le pion
        if (currentPlayer == CellState.BLACK) {
            board.playBlackAt(row, col);
        } else {
            board.playWhiteAt(row, col);
        }

        // 20C : capturer / retourner les pions adverses
        capturePieces(row, col, currentPlayer);

        // Joueur qui vient de jouer
        CellState playerJustPlayed = currentPlayer;

        // Passer au joueur suivant
        switchPlayer();
        CellState nextPlayer = currentPlayer;

        // 20D : si le joueur suivant a au moins un coup, il joue
        if (hasAnyValidMove(nextPlayer)) {
            updatePlayableCells();
            return true;
        }

        // 20D : sinon, on lui passe le tour :
        // si le joueur précédent a encore des coups, on lui redonne la main
        if (hasAnyValidMove(playerJustPlayed)) {
            currentPlayer = playerJustPlayed;
            updatePlayableCells();
            System.out.println("Player " + nextPlayer + " has no valid moves, turn passed back to " + playerJustPlayed);
            return true;
        }

        // Aucun des deux joueurs ne peut jouer : fin de partie
        System.out.println("No valid moves for both players. Game over.");
        gameStarted = false;
        board.markAllPlayableAsEmpty();
        return true;
    }


    /**
     * US 20C - Capture et retourne tous les pions adverses après un coup valide
     * @param row ligne où le pion a été posé (0-7)
     * @param col colonne où le pion a été posé (0-7)
     * @param player joueur qui a posé le pion
     */
    private void capturePieces(int row, int col, CellState player) {
        System.out.println("=== CAPTURING PIECES ===");
        System.out.println("From position (" + row + ", " + col + ") for player " + player);

        // Parcourir les 8 directions
        for (int[] direction : DIRECTIONS) {
            int deltaRow = direction[0];
            int deltaCol = direction[1];

            // Vérifier si cette direction permet une capture (réutilise notre logique 20A)
            if (wouldCapture(row, col, deltaRow, deltaCol, player)) {
                // Cette direction est valide : appliquer les retournements
                flipPiecesInDirection(row, col, deltaRow, deltaCol, player);
                System.out.println("Captured pieces in direction (" + deltaRow + ", " + deltaCol + ")");
            }
        }
    }

    /**
     * US 20C - Retourne les pions dans une direction spécifique
     * @param startRow ligne de départ
     * @param startCol colonne de départ
     * @param deltaRow déplacement en ligne (-1, 0, 1)
     * @param deltaCol déplacement en colonne (-1, 0, 1)
     * @param player joueur qui capture
     */
    private void flipPiecesInDirection(int startRow, int startCol, int deltaRow, int deltaCol, CellState player) {
        int currentRow = startRow + deltaRow;
        int currentCol = startCol + deltaCol;

        // Parcourir et retourner les pions adverses jusqu'au pion allié
        while (currentRow >= 0 && currentRow < board.getBoardSize() &&
                currentCol >= 0 && currentCol < board.getBoardSize()) {

            CellState currentCell = board.cellStateAt(currentRow, currentCol);

            // Si on trouve un pion du même joueur, on s'arrête (tous les pions entre ont été retournés)
            if (currentCell == player) {
                break;
            }

            // Si c'est un pion adverse, on le retourne
            if ((player == CellState.BLACK && currentCell == CellState.WHITE) ||
                    (player == CellState.WHITE && currentCell == CellState.BLACK)) {

                // Retourner le pion
                if (player == CellState.BLACK) {
                    board.playBlackAt(currentRow, currentCol);
                } else {
                    board.playWhiteAt(currentRow, currentCol);
                }

                System.out.println("Flipped piece at (" + currentRow + ", " + currentCol + ")");
            }

            // Continuer dans la direction
            currentRow += deltaRow;
            currentCol += deltaCol;
        }
    }

    /**
     * Change de joueur actuel
     */
    private void switchPlayer() {
        currentPlayer = (currentPlayer == CellState.BLACK) ? CellState.WHITE : CellState.BLACK;
    }
}
