package fr.univ_amu.m1info.board_game_library;

import fr.univ_amu.BoardState;
import fr.univ_amu.IBoardState;
import fr.univ_amu.m1info.board_game_library.graphics.*;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.BoardGameConfiguration;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.LabeledElementConfiguration;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.LabeledElementKind;
import fr.univ_amu.m1info.board_game_library.graphics.configuration.BoardGameDimensions;

import java.util.List;

public class HelloApplication {

    private static class HelloController implements BoardGameController {
        private BoardGameView view;
        private static IBoardState board = new BoardState(); //doit aller dans GameLogic
        private boolean gameStarted = false; // doit aller dans GameLogic
        private boolean currentPlayerIsBlack = true; // Noir commence, doit aller dans GameLogic

        @Override
        public void initializeViewOnStart(BoardGameView view) {
            this.view = view;
            initializeEmptyBoard();
        }
        /**
         * Affiche l'état courant du tableau
         */
        private void printBoard(){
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
            board.reset();
            printBoard();
        }

        /**
         * Place les 4 pions initiaux au centre du plateau
         * Position standard Othello :
         * - (3,3) et (4,4) : blancs
         * - (3,4) et (4,3) : noirs
         */
        private void placeInitialPieces() {
            board.initalConfiguration();
            printBoard();
        }

        /**
         * Démarre une nouvelle partie
         */
        private void startGame() {
            gameStarted = true; // doit aller dans GameLogic
            currentPlayerIsBlack = true; // doit aller dans GameLogic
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
            if (!gameStarted) {  // doit récupérer depuis GameLogic
                return;
            }

            Color pieceColor = currentPlayerIsBlack ? Color.BLACK : Color.WHITE;  
            view.removeShapesAtCell(row, column);
            view.addShapeAtCell(row, column, Shape.CIRCLE, pieceColor);
            currentPlayerIsBlack = !currentPlayerIsBlack;
            /*
             * Remplacer les 4 lignes au dessus par un appel à "playMove" (nom provisoire) de GameLogic, puis un printBoard
             */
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
                    gameStarted = false; // donner à gamelogic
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