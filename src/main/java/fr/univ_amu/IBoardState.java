package fr.univ_amu;
import fr.univ_amu.m1info.CellState;

public interface IBoardState {

    int getBoardSize();

    CellState cellStateAt(int i, int j);

    boolean isBlack(int i, int j);
    boolean isWhite(int i, int j);
    boolean isEmpty(int i, int j);
    boolean blackCanPlay(int i, int j);
    boolean whiteCanPlay(int i, int j);

    void playBlackAt(int i, int j);
    void playWhiteAt(int i, int j);

    void markAsPlayableBlack(int i, int j);
    void markAsPlayableWhite(int i, int j);

    void markAllPlayableAsEmpty();

    void reset();
    void initialConfiguration();

    
}
