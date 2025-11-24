package fr.univ_amu.m1info.othello.model;

public class GameLogic {
    private final IBoardState board;
    private boolean gameStarted;
    private CellState currentPlayer;

    private static final int[][] DIRECTIONS = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
    };

    public GameLogic(IBoardState board) {
        this.board = board;
        this.gameStarted = false;
        this.currentPlayer = CellState.BLACK;
    }

    public void startGame() {
        gameStarted = true;
        currentPlayer = CellState.BLACK;
        board.reset();
        board.initialConfiguration();
        updatePlayableCells();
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
        if (row < 0 || row >= board.getBoardSize() || col < 0 || col >= board.getBoardSize()) {
            return false;
        }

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

        if (currentRow < 0 || currentRow >= board.getBoardSize() ||
                currentCol < 0 || currentCol >= board.getBoardSize()) {
            return false;
        }

        CellState firstCell = board.cellStateAt(currentRow, currentCol);
        if (!((player == CellState.BLACK && firstCell == CellState.WHITE) ||
                (player == CellState.WHITE && firstCell == CellState.BLACK))) {
            return false;
        }

        currentRow += deltaRow;
        currentCol += deltaCol;

        while (currentRow >= 0 && currentRow < board.getBoardSize() &&
                currentCol >= 0 && currentCol < board.getBoardSize()) {

            CellState currentCell = board.cellStateAt(currentRow, currentCol);

            if (currentCell == CellState.EMPTY ||
                    currentCell == CellState.MAYBEBLACK ||
                    currentCell == CellState.MAYBEWHITE) {
                return false;
            }

            if (currentCell == player) {
                return true;
            }

            currentRow += deltaRow;
            currentCol += deltaCol;
        }
        return false;
    }

    public void updatePlayableCells() {
        board.markAllPlayableAsEmpty();
        for (int row = 0; row < board.getBoardSize(); row++) {
            for (int col = 0; col < board.getBoardSize(); col++) {
                if (isValidMove(row, col, currentPlayer)) {
                    if (currentPlayer == CellState.BLACK) {
                        board.markAsPlayableBlack(row, col);
                    } else {
                        board.markAsPlayableWhite(row, col);
                    }
                }
            }
        }
    }

    public boolean hasAnyValidMove(CellState player) {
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
        if (!gameStarted) {
            return false;
        }

        if (!isValidMove(row, col, currentPlayer)) {
            return false;
        }

        if (currentPlayer == CellState.BLACK) {
            board.playBlackAt(row, col);
        } else {
            board.playWhiteAt(row, col);
        }

        capturePieces(row, col, currentPlayer);
        CellState playerJustPlayed = currentPlayer;
        switchPlayer();
        CellState nextPlayer = currentPlayer;

        if (hasAnyValidMove(nextPlayer)) {
            updatePlayableCells();
            return true;
        }

        if (hasAnyValidMove(playerJustPlayed)) {
            currentPlayer = playerJustPlayed;
            updatePlayableCells();
            return true;
        }

        gameStarted = false;
        board.markAllPlayableAsEmpty();
        return true;
    }

    private void capturePieces(int row, int col, CellState player) {
        for (int[] direction : DIRECTIONS) {
            if (wouldCapture(row, col, direction[0], direction[1], player)) {
                flipPiecesInDirection(row, col, direction[0], direction[1], player);
            }
        }
    }

    private void flipPiecesInDirection(int startRow, int startCol, int deltaRow, int deltaCol, CellState player) {
        int currentRow = startRow + deltaRow;
        int currentCol = startCol + deltaCol;

        while (currentRow >= 0 && currentRow < board.getBoardSize() &&
                currentCol >= 0 && currentCol < board.getBoardSize()) {

            CellState currentCell = board.cellStateAt(currentRow, currentCol);

            if (currentCell == player) {
                break;
            }

            if ((player == CellState.BLACK && currentCell == CellState.WHITE) ||
                    (player == CellState.WHITE && currentCell == CellState.BLACK)) {
                if (player == CellState.BLACK) {
                    board.playBlackAt(currentRow, currentCol);
                } else {
                    board.playWhiteAt(currentRow, currentCol);
                }
            }

            currentRow += deltaRow;
            currentCol += deltaCol;
        }
    }

    private void switchPlayer() {
        currentPlayer = (currentPlayer == CellState.BLACK) ? CellState.WHITE : CellState.BLACK;
    }

    public int getBlackScore() {
        int count = 0;
        for (int i = 0; i < board.getBoardSize(); i++) {
            for (int j = 0; j < board.getBoardSize(); j++) {
                if (board.isBlack(i, j)) count++;
            }
        }
        return count;
    }

    public int getWhiteScore() {
        int count = 0;
        for (int i = 0; i < board.getBoardSize(); i++) {
            for (int j = 0; j < board.getBoardSize(); j++) {
                if (board.isWhite(i, j)) count++;
            }
        }
        return count;
    }

    public int[] getCurrentScores() {
        return new int[]{getBlackScore(), getWhiteScore()};
    }

    public String getScoreString() {
        return "Noir: " + getBlackScore() + " - Blanc: " + getWhiteScore();
    }

    public boolean isGameOver() {
        if (!gameStarted) return true;
        return !hasAnyValidMove(CellState.BLACK) && !hasAnyValidMove(CellState.WHITE);
    }

    public CellState getWinner() {
        int blackScore = getBlackScore();
        int whiteScore = getWhiteScore();
        if (blackScore > whiteScore) return CellState.BLACK;
        if (whiteScore > blackScore) return CellState.WHITE;
        return CellState.EMPTY;
    }

    public String getGameOverMessage() {
        if (!isGameOver()) return "";
        int blackScore = getBlackScore();
        int whiteScore = getWhiteScore();
        CellState winner = getWinner();

        StringBuilder msg = new StringBuilder();
        msg.append("🏁 Fin de partie\n");
        msg.append("Noir ").append(blackScore).append(" - Blanc ").append(whiteScore).append("\n");

        if (winner == CellState.BLACK) {
            msg.append("🏆 Les Noirs gagnent !");
        } else if (winner == CellState.WHITE) {
            msg.append("🏆 Les Blancs gagnent !");
        } else {
            msg.append("🤝 Égalité !");
        }
        return msg.toString();
    }
}