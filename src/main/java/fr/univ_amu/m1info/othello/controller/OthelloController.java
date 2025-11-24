package fr.univ_amu.m1info.othello.controller;

import fr.univ_amu.m1info.othello.model.BoardState;
import fr.univ_amu.m1info.othello.model.GameLogic;
import fr.univ_amu.m1info.othello.model.CellState;
import fr.univ_amu.m1info.othello.view.IOthelloView;

public class OthelloController {
    private final GameLogic gameLogic;
    private final IOthelloView view;

    public OthelloController(IOthelloView view) {
        this.view = view;
        this.gameLogic = new GameLogic(new BoardState());
    }

    public void initializeView() {
        view.resetBoardDisplay();
        view.displayBoard(gameLogic.getBoard());
        view.updatePlayerIndicator("Cliquez sur 'Commencer la partie'");
        view.updateScoreDisplay("Score: Noir: 0 - Blanc: 0");
        view.displayGameResult("");
    }

    public void startGame() {
        view.resetBoardDisplay();
        gameLogic.startGame();
        view.displayBoard(gameLogic.getBoard());
        updatePlayerIndicator();
        updateScoreDisplay();
        view.displayGameResult("");
        view.hideStartButton();
        view.showResetButton();
    }

    public void handleBoardClick(int row, int column) {
        if (!gameLogic.isGameStarted()) return;

        if (gameLogic.playMove(row, column)) {
            view.displayBoard(gameLogic.getBoard());
            updatePlayerIndicator();
            updateScoreDisplay();
            checkGameOver();
        }
    }

    public void resetGame() {
        view.hideResetButton();
        view.showStartButton();
        gameLogic.stopGame();
        view.resetBoardDisplay();
        initializeView();
    }

    public void startNewGameAfterEnd() {
        view.hideNewGameButton();
        view.showResetButton();
        view.displayGameResult("");
        startGame();
    }

    private void updatePlayerIndicator() {
        if (gameLogic.isGameStarted()) {
            String text = (gameLogic.getCurrentPlayer() == CellState.BLACK) ?
                    "Joueur actif : Noir" : "Joueur actif : Blanc";
            view.updatePlayerIndicator(text);
        }
    }

    private void updateScoreDisplay() {
        if (gameLogic.isGameStarted()) {
            view.updateScoreDisplay("Score: " + gameLogic.getScoreString());
        } else {
            view.updateScoreDisplay("Score: Noir: 0 - Blanc: 0");
        }
    }

    private void checkGameOver() {
        if (gameLogic.isGameOver()) {
            int blackScore = gameLogic.getBlackScore();
            int whiteScore = gameLogic.getWhiteScore();
            String winner = blackScore > whiteScore ? "Victoire Noir !" :
                    whiteScore > blackScore ? "Victoire Blanc !" : "Égalité !";

            view.displayGameResult("🏁 " + blackScore + "-" + whiteScore + " " + winner);
            view.updatePlayerIndicator("");
            view.updateScoreDisplay("");
            view.hideResetButton();
            view.showNewGameButton();
        }
    }

    public void quit() {
        System.exit(0);
    }
}