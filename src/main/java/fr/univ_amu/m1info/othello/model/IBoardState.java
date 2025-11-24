package fr.univ_amu.m1info.othello.model;

public interface IBoardState {
    int getBoardSize();
    CellState cellStateAt(int row, int col);
    boolean isBlack(int row, int col);
    boolean isWhite(int row, int col);
    boolean blackCanPlay(int row, int col);
    boolean whiteCanPlay(int row, int col);
    void playBlackAt(int row, int col);
    void playWhiteAt(int row, int col);
    void markBlackPlayable(int row, int col);
    void markWhitePlayable(int row, int col);
    void markAllPlayableAsEmpty();
    void reset();
    int countBlackPieces();
    int countWhitePieces();
    boolean isEmpty(int row, int col);
    void initialConfiguration();
    void markAsPlayableBlack(int row, int col);
    void markAsPlayableWhite(int row, int col);
    void setCell(int row, int col, CellState state);
    boolean isOpponent(int row, int col, CellState player);
    void clearBoard();
}