package fr.univ_amu.m1info.board_game_library;

import fr.univ_amu.m1info.board_game_library.graphics.*;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.BoardGameConfiguration;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.LabeledElementConfiguration;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.LabeledElementKind;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.BoardGameDimensions;

import java.util.List;

public class HelloApplication {

    private static class HelloController implements BoardGameController {
        private BoardGameView view;
        private boolean gameStarted = false;
        private boolean currentPlayerIsBlack = true; // Noir commence

        @Override
        public void initializeViewOnStart(BoardGameView view) {
            this.view = view;
            initializeEmptyBoard();
        }

        /**
         * Initialise le plateau avec un damier alternant vert clair et vert sombre
         */
        private void initializeEmptyBoard() {
            for (int row = 0; row < 8; row++) {
                for (int column = 0; column < 8; column++) {
                    boolean isEven = (row + column) % 2 == 0;
                    Color cellColor = isEven ? Color.LIGHTGREEN : Color.DARKGREEN;
                    view.setCellColor(row, column, cellColor);
                }
            }
        }

        /**
         * Place les 4 pions initiaux au centre du plateau
         * Position standard Othello :
         * - (3,3) et (4,4) : blancs
         * - (3,4) et (4,3) : noirs
         */
        private void placeInitialPieces() {
            // Pions blancs
            view.addShapeAtCell(3, 3, Shape.CIRCLE, Color.WHITE);
            view.addShapeAtCell(4, 4, Shape.CIRCLE, Color.WHITE);

            // Pions noirs
            view.addShapeAtCell(3, 4, Shape.CIRCLE, Color.BLACK);
            view.addShapeAtCell(4, 3, Shape.CIRCLE, Color.BLACK);
        }

        /**
         * Démarre une nouvelle partie
         */
        private void startGame() {
            gameStarted = true;
            currentPlayerIsBlack = true;
            view.resetBoard();
            initializeEmptyBoard();
            placeInitialPieces();
            updatePlayerIndicator();
            view.removeLabeledElement("StartButton");
            view.addButton("Nouvelle partie", "ResetButton");
        }

        /**
         * Met à jour l'indicateur du joueur actif
         */
        private void updatePlayerIndicator() {
            String playerText = currentPlayerIsBlack ?
                    "Joueur actif : Noir" : "Joueur actif : Blanc";
            view.updateLabeledElement("PlayerIndicator", playerText);
        }

        /**
         * Gère le clic sur une case du plateau
         */
        @Override
        public void boardActionOnClick(int row, int column) {
            if (!gameStarted) {
                return;
            }

            Color pieceColor = currentPlayerIsBlack ? Color.BLACK : Color.WHITE;
            view.removeShapesAtCell(row, column);
            view.addShapeAtCell(row, column, Shape.CIRCLE, pieceColor);
            currentPlayerIsBlack = !currentPlayerIsBlack;
            updatePlayerIndicator();
        }

        /**
         * Gère les clics sur les boutons
         */
        @Override
        public void buttonActionOnClick(String buttonId) {
            switch (buttonId) {
                case "StartButton" -> startGame();

                case "ResetButton" -> {
                    view.removeLabeledElement("ResetButton");
                    view.addButton("Commencer la partie", "StartButton");
                    gameStarted = false;
                    view.resetBoard();
                    initializeEmptyBoard();
                    view.updateLabeledElement("PlayerIndicator", "Cliquez sur 'Commencer la partie'");
                }

                case "QuitButton" -> {
                    System.exit(0);
                }

                default -> throw new IllegalStateException("Bouton inconnu : " + buttonId);
            }
        }
    }

    public static void main(String[] args) {
        BoardGameConfiguration boardGameConfiguration = new BoardGameConfiguration(
                "Othello",
                new BoardGameDimensions(8, 8),
                List.of(
                        new LabeledElementConfiguration("Commencer la partie", "StartButton", LabeledElementKind.BUTTON),
                        new LabeledElementConfiguration("Quitter", "QuitButton", LabeledElementKind.BUTTON),
                        new LabeledElementConfiguration("Cliquez sur 'Commencer la partie'", "PlayerIndicator", LabeledElementKind.TEXT)
                )
        );

        BoardGameController controller = new HelloController();
        BoardGameApplicationLauncher launcher = JavaFXBoardGameApplicationLauncher.getInstance();
        launcher.launchApplication(boardGameConfiguration, controller);
    }
}