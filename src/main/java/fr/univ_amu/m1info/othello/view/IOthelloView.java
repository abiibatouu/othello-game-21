package fr.univ_amu.m1info.othello.view;

import fr.univ_amu.m1info.othello.model.IBoardState;

public interface IOthelloView {
    void displayBoard(IBoardState board);
    void updatePlayerIndicator(String playerText);
    void updateScoreDisplay(String scoreText);
    void displayGameResult(String message);
    void resetBoardDisplay();
    void showStartButton();
    void hideStartButton();
    void showResetButton();
    void hideResetButton();
    void showNewGameButton();
    void hideNewGameButton();
}