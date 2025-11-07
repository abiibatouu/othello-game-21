package fr.univ_amu.m1info.board_game_library;

import fr.univ_amu.BoardState;
import fr.univ_amu.IBoardState;
import fr.univ_amu.GameLogic;
import fr.univ_amu.m1info.CellState;
import fr.univ_amu.m1info.board_game_library.graphics.*;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.BoardGameConfiguration;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.LabeledElementConfiguration;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.LabeledElementKind;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.BoardGameDimensions;

import java.util.List;

public class HelloApplication {

    private static class HelloController implements BoardGameController {
        private BoardGameView view;
        private static GameLogic gameLogic = new GameLogic(new BoardState()); // Logique métier centralisée

        @Override
        public void initializeViewOnStart(BoardGameView view) {
            this.view = view;
            initializeEmptyBoard();
        }

        /**
         * Affiche l'état courant du tableau
         */
        private void printBoard(){
            IBoardState board = gameLogic.getBoard(); // Utiliser GameLogic
            for (int row = 0; row < board.getBoardSize(); row++) {
                for (int column = 0; column < board.getBoardSize(); column++) {
                    view.removeShapesAtCell(row, column);
                    Color cellColor = Color.GREEN;
                    if (board.blackCanPlay(row, column)){
                        cellColor = Color.DARKGREEN;
                    }
                    if (board.whiteCanPlay(row, column)){
                        cellColor = Color.LIGHTGREEN;
                    }
                    view.setCellColor(row, column, cellColor);
                    if (board.isBlack(row, column)) {
                        view.addShapeAtCell(row, column, Shape.CIRCLE, Color.BLACK);
                    }
                    if (board.isWhite(row, column)) {
                        view.addShapeAtCell(row, column, Shape.CIRCLE, Color.WHITE);
                    }
                }
            }
        }

        /**
         * Initialise le plateau avec un damier alternant vert clair et vert sombre
         */
        private void initializeEmptyBoard() {
            gameLogic.resetGame(); // Utiliser GameLogic
            printBoard();
        }

        /**
         * Démarre une nouvelle partie
         */
        private void startGame() {
            view.resetBoard();
            gameLogic.startGame(); // Déléguer à GameLogic (fait déjà reset + config initiale + update cells)
            printBoard(); // Afficher le plateau avec les pions initiaux et cases jouables
            updatePlayerIndicator();
            view.removeLabeledElement("StartButton");
            view.addButton("Nouvelle partie", "ResetButton");
        }

        /**
         * Met à jour l'indicateur du joueur actif
         */
        private void updatePlayerIndicator() {
            String playerText = (gameLogic.getCurrentPlayer() == CellState.BLACK) ?
                    "Joueur actif : Noir" : "Joueur actif : Blanc";
            view.updateLabeledElement("PlayerIndicator", playerText);
        }

        /**
         * Gère le clic sur une case du plateau
         * US 20A & 20B : Seuls les coups valides sont autorisés
         */
        @Override
        public void boardActionOnClick(int row, int column) {
            if (!gameLogic.isGameStarted()) {  // Utiliser GameLogic
                return;
            }

            // US 20B : Tentative de jouer le coup (validation automatique dans GameLogic)
            if (gameLogic.playMove(row, column)) {
                // Coup valide joué : mettre à jour l'affichage
                printBoard();
                updatePlayerIndicator();
            }
            // Si coup invalide : gameLogic.playMove() retourne false et rien ne se passe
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
                    gameLogic.stopGame(); // Utiliser GameLogic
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