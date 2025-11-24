package fr.univ_amu.m1info.othello.model;

public class BoardState implements IBoardState {
    private static final int BOARD_SIZE = 8;
    private final CellState[][] board;

    public BoardState() {
        board = new CellState[BOARD_SIZE][BOARD_SIZE];
        reset();
    }

    @Override
    public int getBoardSize() {
        return BOARD_SIZE;
    }

    @Override
    public CellState cellStateAt(int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return CellState.EMPTY;
        }
        return board[row][col];
    }

    @Override
    public boolean isBlack(int row, int col) {
        return cellStateAt(row, col) == CellState.BLACK;
    }

    @Override
    public boolean isWhite(int row, int col) {
        return cellStateAt(row, col) == CellState.WHITE;
    }

    @Override
    public boolean blackCanPlay(int row, int col) {
        return cellStateAt(row, col) == CellState.MAYBEBLACK;
    }

    @Override
    public boolean whiteCanPlay(int row, int col) {
        return cellStateAt(row, col) == CellState.MAYBEWHITE;
    }

    @Override
    public void playBlackAt(int row, int col) {
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            board[row][col] = CellState.BLACK;
        }
    }

    @Override
    public void playWhiteAt(int row, int col) {
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            board[row][col] = CellState.WHITE;
        }
    }

    @Override
    public void markBlackPlayable(int row, int col) {
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            board[row][col] = CellState.MAYBEBLACK;
        }
    }

    @Override
    public void markWhitePlayable(int row, int col) {
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            board[row][col] = CellState.MAYBEWHITE;
        }
    }

    @Override
    public void markAllPlayableAsEmpty() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (board[row][col] == CellState.MAYBEBLACK ||
                        board[row][col] == CellState.MAYBEWHITE) {
                    board[row][col] = CellState.EMPTY;
                }
            }
        }
    }

    @Override
    public void reset() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                board[row][col] = CellState.EMPTY;
            }
        }
        board[3][3] = CellState.WHITE;
        board[3][4] = CellState.BLACK;
        board[4][3] = CellState.BLACK;
        board[4][4] = CellState.WHITE;
    }

    @Override
    public void clearBoard() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                board[row][col] = CellState.EMPTY;
            }
        }
    }

    @Override
    public int countBlackPieces() {
        int count = 0;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (board[row][col] == CellState.BLACK) {
                    count++;
                }
            }
        }
        return count;
    }

    @Override
    public int countWhitePieces() {
        int count = 0;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (board[row][col] == CellState.WHITE) {
                    count++;
                }
            }
        }
        return count;
    }

    @Override
    public boolean isEmpty(int row, int col) {
        return cellStateAt(row, col) == CellState.EMPTY;
    }

    @Override
    public void initialConfiguration() {
        reset();
    }

    @Override
    public void markAsPlayableBlack(int row, int col) {
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            board[row][col] = CellState.MAYBEBLACK;
        }
    }

    @Override
    public void markAsPlayableWhite(int row, int col) {
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            board[row][col] = CellState.MAYBEWHITE;
        }
    }

    @Override
    public void setCell(int row, int col, CellState state) {
        if (row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE) {
            board[row][col] = state;
        }
    }

    @Override
    public boolean isOpponent(int row, int col, CellState player) {
        CellState cellState = cellStateAt(row, col);
        if (player == CellState.BLACK) {
            return cellState == CellState.WHITE;
        } else if (player == CellState.WHITE) {
            return cellState == CellState.BLACK;
        }
        return false;
    }
}