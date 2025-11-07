package fr.univ_amu.m1info.board_game_library;
import fr.univ_amu.m1info.CellState;

public interface IBoardState {

    CellState cellStateAt(int i, int j);

    boolean isBlack(int i, int j);
    boolean isWhite(int i, int j);
    boolean isEmpty(int i, int j);
    boolean blackCanPlay(int i, int j);
    boolean whiteCanPlay(int i, int j);

    void playBlackAt(int i, int j);
    void playWhiteAt(int i, int j);

    void markAsPlayableBlack(int i, int j);
    void markASPlayableWhite(int i, int j);

    void reset();
    void initalConfiguration();

    
}
