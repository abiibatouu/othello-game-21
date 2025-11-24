package fr.univ_amu.m1info.board_game_library;

import fr.univ_amu.m1info.othello.model.IBoardState;
import fr.univ_amu.m1info.othello.controller.OthelloController;
import fr.univ_amu.m1info.othello.view.IOthelloView;
import fr.univ_amu.m1info.board_game_library.graphics.*;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.*;
import java.util.List;

public class HelloApplication {

    private static class OthelloViewAdapter implements IOthelloView {
        private final BoardGameView boardGameView;

        public OthelloViewAdapter(BoardGameView boardGameView) {
            this.boardGameView = boardGameView;
        }

        @Override
        public void displayBoard(IBoardState board) {
            for (int row = 0; row < board.getBoardSize(); row++) {
                for (int column = 0; column < board.getBoardSize(); column++) {
                    boardGameView.removeShapesAtCell(row, column);

                    Color cellColor = Color.GREEN;
                    if (board.blackCanPlay(row, column)) cellColor = Color.DARKGREEN;
                    if (board.whiteCanPlay(row, column)) cellColor = Color.LIGHTGREEN;
                    boardGameView.setCellColor(row, column, cellColor);

                    if (board.isBlack(row, column)) {
                        boardGameView.addShapeAtCell(row, column, Shape.CIRCLE, Color.BLACK);
                    }
                    if (board.isWhite(row, column)) {
                        boardGameView.addShapeAtCell(row, column, Shape.CIRCLE, Color.WHITE);
                    }
                }
            }
        }

        @Override
        public void updatePlayerIndicator(String playerText) {
            boardGameView.updateLabeledElement("PlayerIndicator", playerText);
        }

        @Override
        public void updateScoreDisplay(String scoreText) {
            boardGameView.updateLabeledElement("ScoreIndicator", scoreText);
        }

        @Override
        public void displayGameResult(String message) {
            boardGameView.updateLabeledElement("GameResult", message);
        }

        @Override
        public void resetBoardDisplay() {
            boardGameView.resetBoard();
        }

        @Override
        public void showStartButton() {
            boardGameView.addButton("Commencer la partie", "StartButton");
        }

        @Override
        public void hideStartButton() {
            boardGameView.removeLabeledElement("StartButton");
        }

        @Override
        public void showResetButton() {
            boardGameView.addButton("Nouvelle partie", "ResetButton");
        }

        @Override
        public void hideResetButton() {
            boardGameView.removeLabeledElement("ResetButton");
        }

        @Override
        public void showNewGameButton() {
            boardGameView.addButton("Nouvelle partie", "NewGameButton");
        }

        @Override
        public void hideNewGameButton() {
            boardGameView.removeLabeledElement("NewGameButton");
        }
    }

    private static class HelloController implements BoardGameController {
        private OthelloController othelloController;

        @Override
        public void initializeViewOnStart(BoardGameView view) {
            IOthelloView othelloView = new OthelloViewAdapter(view);
            this.othelloController = new OthelloController(othelloView);
            othelloController.initializeView();
        }

        @Override
        public void boardActionOnClick(int row, int column) {
            othelloController.handleBoardClick(row, column);
        }

        @Override
        public void buttonActionOnClick(String buttonId) {
            switch (buttonId) {
                case "StartButton" -> othelloController.startGame();
                case "ResetButton" -> othelloController.resetGame();
                case "NewGameButton" -> othelloController.startNewGameAfterEnd();
                case "QuitButton" -> othelloController.quit();
                default -> throw new IllegalStateException("Bouton inconnu : " + buttonId);
            }
        }
    }

    public static void main(String[] args) {
        BoardGameConfiguration config = new BoardGameConfiguration(
                "Othello",
                new BoardGameDimensions(8, 8),
                List.of(
                        new LabeledElementConfiguration("Commencer la partie", "StartButton", LabeledElementKind.BUTTON),
                        new LabeledElementConfiguration("Quitter", "QuitButton", LabeledElementKind.BUTTON),
                        new LabeledElementConfiguration("Cliquez sur 'Commencer la partie'", "PlayerIndicator", LabeledElementKind.TEXT),
                        new LabeledElementConfiguration("Score: Noir: 0 - Blanc: 0", "ScoreIndicator", LabeledElementKind.TEXT),
                        new LabeledElementConfiguration("", "GameResult", LabeledElementKind.TEXT)
                )
        );

        BoardGameController controller = new HelloController();
        BoardGameApplicationLauncher launcher = JavaFXBoardGameApplicationLauncher.getInstance();
        launcher.launchApplication(config, controller);
    }
}