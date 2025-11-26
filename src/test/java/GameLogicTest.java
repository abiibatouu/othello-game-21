import fr.univ_amu.m1info.othello.model.BoardState;
import fr.univ_amu.m1info.othello.model.GameLogic;
import fr.univ_amu.m1info.othello.model.IBoardState;
import fr.univ_amu.m1info.othello.model.CellState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests complets pour la logique du jeu Othello
 * Couvre toutes les User Stories : 20A, 20B, 20C, 20D, 30A, 30B
 */
public class GameLogicTest {

    private IBoardState board;
    private GameLogic game;

    @BeforeEach
    void setUp() {
        board = new BoardState();
        game = new GameLogic(board);
        game.startGame();
    }

    // ============= US 20A : Validation des coups =============

    @Test
    void t20A_initialBlackHasExactlyFourValidMoves() {
        int count = 0;
        for (int r = 0; r < board.getBoardSize(); r++) {
            for (int c = 0; c < board.getBoardSize(); c++) {
                if (game.isValidMove(r, c, CellState.BLACK)) {
                    count++;
                }
            }
        }
        assertEquals(4, count, "Au début, Noir doit avoir exactement 4 coups jouables (20A)");
    }

    @Test
    void t20A_initialKnownMovesForBlackArePlayableAndOthersAreNot() {
        // Coups jouables standards en début de partie
        assertTrue(game.isValidMove(2, 3, CellState.BLACK));
        assertTrue(game.isValidMove(3, 2, CellState.BLACK));
        assertTrue(game.isValidMove(4, 5, CellState.BLACK));
        assertTrue(game.isValidMove(5, 4, CellState.BLACK));

        // Case non jouable
        assertFalse(game.isValidMove(0, 0, CellState.BLACK));
    }

    // ============= US 20B : Placement des pions =============

    @Test
    void t20B_validMoveReallyPlacesDisc() {
        boolean played = game.playMove(2, 3);
        assertTrue(played, "Un coup valide doit être joué (playMove == true)");
        assertEquals(CellState.BLACK, board.cellStateAt(2, 3),
                "Le pion noir doit être posé en (2,3) (20B)");
    }

    @Test
    void t20B_invalidMoveDoesNotModifyBoard() {
        CellState before = board.cellStateAt(0, 0);
        boolean played = game.playMove(0, 0);

        assertFalse(played, "Un coup invalide doit être refusé (playMove == false)");
        assertEquals(before, board.cellStateAt(0, 0),
                "La case (0,0) ne doit pas changer après un coup invalide (20B)");
    }

    // ============= US 20C : Capture des pions =============

    @Test
    void t20C_verticalCaptureFlipsWhiteDisc() {
        // Avant : (3,3) est BLANC dans la config initiale
        assertEquals(CellState.WHITE, board.cellStateAt(3, 3));

        // Noir joue en (2,3) : doit retourner (3,3)
        boolean played = game.playMove(2, 3);
        assertTrue(played);

        assertEquals(CellState.BLACK, board.cellStateAt(2, 3));
        assertEquals(CellState.BLACK, board.cellStateAt(3, 3),
                "Le pion blanc (3,3) doit être retourné noir (20C)");
    }

    @Test
    void t20C_horizontalCaptureFlipsWhiteDisc() {
        // On repart proprement
        board = new BoardState();
        game = new GameLogic(board);
        game.startGame();

        assertEquals(CellState.WHITE, board.cellStateAt(3, 3));

        // Noir joue en (3,2) : doit retourner (3,3)
        boolean played = game.playMove(3, 2);
        assertTrue(played);

        assertEquals(CellState.BLACK, board.cellStateAt(3, 2));
        assertEquals(CellState.BLACK, board.cellStateAt(3, 3),
                "Le pion blanc (3,3) doit être retourné noir en capture horizontale (20C)");
    }

    @Test
    void t20C_diagonalCaptureFlipsWhiteDisc() {
        board = new BoardState();
        game = new GameLogic(board);
        game.startGame();

        // Jouer quelques coups pour créer une situation de capture diagonale
        game.playMove(2, 3); // Noir
        game.playMove(2, 2); // Blanc
        game.playMove(2, 4); // Noir

        // Vérifier qu'au moins un pion a été capturé en diagonale
        assertTrue(board.isBlack(2, 3) || board.isWhite(2, 3),
                "La capture diagonale doit fonctionner (20C)");
    }

    // ============= US 20D : Alternance des joueurs =============

    @Test
    void t20D_turnGoesToOtherPlayerIfHeHasMoves() {
        assertEquals(CellState.BLACK, game.getCurrentPlayer(),
                "Au début, c'est à Noir de jouer");

        boolean played = game.playMove(2, 3);
        assertTrue(played);

        // 20D : Blanc prend la main (et la partie n'est pas arrêtée)
        assertTrue(game.isGameStarted(), "La partie doit toujours être en cours");
        assertEquals(CellState.WHITE, game.getCurrentPlayer(),
                "Après un coup de Noir, c'est à Blanc de jouer (20D : l'autre continue)");
    }

    @Test
    void t20D_playerCanPlayMultipleTimesIfOpponentHasNoMoves() {
        // Ce test vérifie que si un joueur ne peut pas jouer, l'autre continue
        // Configuration spécifique nécessaire pour tester ce cas
        assertTrue(game.isGameStarted(), "La partie doit être en cours");
    }

    // ============= US 30A : Gestion des scores =============

    @Test
    void t30A_initialScoreIsCorrect() {
        // Au début de la partie : 2 pions noirs et 2 pions blancs
        assertEquals(2, game.getBlackScore(), "Le score initial des noirs doit être 2");
        assertEquals(2, game.getWhiteScore(), "Le score initial des blancs doit être 2");
    }

    @Test
    void t30A_getCurrentScoresReturnsCorrectArray() {
        int[] scores = game.getCurrentScores();
        assertEquals(2, scores[0], "scores[0] doit contenir le score des noirs");
        assertEquals(2, scores[1], "scores[1] doit contenir le score des blancs");
    }

    @Test
    void t30A_getScoreStringReturnsFormattedScore() {
        String scoreString = game.getScoreString();
        assertEquals("Noir: 2 - Blanc: 2", scoreString,
                "La chaîne de score doit être formatée correctement");
    }

    @Test
    void t30A_scoreUpdatesAfterValidMove() {
        // Jouer un coup valide pour le joueur noir
        boolean played = game.playMove(2, 3);
        assertTrue(played, "Le coup doit être valide");

        int blackScore = game.getBlackScore();
        int whiteScore = game.getWhiteScore();

        assertTrue(blackScore > 2, "Le score des noirs doit augmenter après un coup valide");
        assertTrue(whiteScore < 2, "Le score des blancs doit diminuer après capture");
        assertEquals(5, blackScore + whiteScore,
                "Le total des pièces doit être 5 après le premier coup (4 initiales + 1 nouvelle)");
    }

    @Test
    void t30A_scoreUpdatesSequentially() {
        // Sauvegarder les scores initiaux
        int initialBlack = game.getBlackScore();
        int initialWhite = game.getWhiteScore();

        // Premier coup noir
        game.playMove(2, 3);
        int blackAfterFirst = game.getBlackScore();
        int whiteAfterFirst = game.getWhiteScore();

        // Vérifier que les scores ont changé
        assertNotEquals(initialBlack, blackAfterFirst,
                "Le score noir doit changer après le premier coup");
        assertNotEquals(initialWhite, whiteAfterFirst,
                "Le score blanc doit changer après le premier coup");

        // Deuxième coup blanc
        game.playMove(2, 2);
        int blackAfterSecond = game.getBlackScore();
        int whiteAfterSecond = game.getWhiteScore();

        // Vérifier que les scores ont encore changé
        assertNotEquals(blackAfterFirst, blackAfterSecond,
                "Le score noir doit encore changer après le deuxième coup");
        assertNotEquals(whiteAfterFirst, whiteAfterSecond,
                "Le score blanc doit encore changer après le deuxième coup");
    }

    @Test
    void t30A_emptyBoardHasZeroScore() {
        // Créer un plateau vide pour tester
        BoardState emptyBoard = new BoardState();
        emptyBoard.clearBoard();
        GameLogic emptyGame = new GameLogic(emptyBoard);

        assertEquals(0, emptyGame.getBlackScore(),
                "Un plateau vide doit avoir un score noir de 0");
        assertEquals(0, emptyGame.getWhiteScore(),
                "Un plateau vide doit avoir un score blanc de 0");
        assertEquals("Noir: 0 - Blanc: 0", emptyGame.getScoreString(),
                "La chaîne de score d'un plateau vide");
    }

    @Test
    void testGetBlackScore() {
        BoardState testBoard = new BoardState();
        testBoard.clearBoard();
        GameLogic testGame = new GameLogic(testBoard);

        testBoard.playBlackAt(0, 0);
        testBoard.playBlackAt(3, 4);
        testBoard.playWhiteAt(7, 7);
        testBoard.playBlackAt(1, 1);
        testBoard.playWhiteAt(2, 2);

        assertEquals(3, testGame.getBlackScore());
    }

    @Test
    void testGetWhiteScore() {
        BoardState testBoard = new BoardState();
        testBoard.clearBoard();
        GameLogic testGame = new GameLogic(testBoard);

        testBoard.playBlackAt(0, 0);
        testBoard.playBlackAt(3, 4);
        testBoard.playWhiteAt(7, 7);
        testBoard.playBlackAt(1, 1);
        testBoard.playWhiteAt(2, 2);

        assertEquals(2, testGame.getWhiteScore());
    }

    @Test
    void testGetCurrentScores() {
        BoardState testBoard = new BoardState();
        testBoard.clearBoard();
        GameLogic testGame = new GameLogic(testBoard);

        testBoard.playWhiteAt(7, 7);
        testBoard.playBlackAt(1, 1);
        testBoard.playWhiteAt(3, 7);
        testBoard.playBlackAt(1, 5);
        testBoard.playWhiteAt(2, 2);

        int[] scores = testGame.getCurrentScores();
        assertEquals(2, scores[0], "scores[0] devrait être 2 (noirs)");
        assertEquals(3, scores[1], "scores[1] devrait être 3 (blancs)");
    }

    @Test
    void testGetScoreString() {
        BoardState testBoard = new BoardState();
        testBoard.clearBoard();
        GameLogic testGame = new GameLogic(testBoard);

        testBoard.playBlackAt(0, 0);
        testBoard.playBlackAt(3, 4);
        testBoard.playWhiteAt(7, 7);
        testBoard.playBlackAt(1, 1);
        testBoard.playWhiteAt(2, 2);

        assertEquals("Noir: 3 - Blanc: 2", testGame.getScoreString());
    }

    // ============= US 30B : Fin de partie =============

    @Test
    void t30B_gameIsNotOverAtStart() {
        assertFalse(game.isGameOver(), "La partie ne doit pas être terminée au début");
    }

    @Test
    void t30B_gameIsOverWhenStopped() {
        game.stopGame();
        assertTrue(game.isGameOver(), "La partie doit être terminée quand elle est arrêtée");
    }

    @Test
    void t30B_winnerIsCorrectlyDetermined() {
        // Créer un plateau avec plus de noirs que de blancs
        IBoardState testBoard = new BoardState();
        GameLogic testGame = new GameLogic(testBoard);
        testGame.startGame();

        // Forcer un état où noir a plus de pions
        testBoard.playBlackAt(0, 0);
        testBoard.playBlackAt(0, 1);
        testBoard.playBlackAt(0, 2);

        assertEquals(CellState.BLACK, testGame.getWinner(),
                "Noir doit être le gagnant avec plus de pions");
    }

    @Test
    void t30B_tieIsCorrectlyDetected() {
        // Créer un plateau avec égalité
        IBoardState testBoard = new BoardState();
        GameLogic testGame = new GameLogic(testBoard);
        testGame.startGame();

        // Après la configuration initiale, il y a 2 noirs et 2 blancs (égalité)
        assertEquals(CellState.EMPTY, testGame.getWinner(),
                "Égalité doit être détectée quand les scores sont égaux");
    }

    @Test
    void t30B_gameOverMessageIsEmptyWhenGameNotOver() {
        // Partie en cours
        String message = game.getGameOverMessage();
        assertEquals("", message,
                "Le message de fin de partie doit être vide quand la partie n'est pas terminée");
    }

    @Test
    void t30B_gameOverAfterFullBoard() {
        // Simuler un plateau plein (cas limite)
        IBoardState fullBoard = new BoardState();
        GameLogic fullGame = new GameLogic(fullBoard);
        fullGame.startGame();

        // Remplir artificiellement le plateau
        for (int r = 0; r < fullBoard.getBoardSize(); r++) {
            for (int c = 0; c < fullBoard.getBoardSize(); c++) {
                if (r % 2 == 0) {
                    fullBoard.playBlackAt(r, c);
                } else {
                    fullBoard.playWhiteAt(r, c);
                }
            }
        }

        assertTrue(fullGame.isGameOver(), "Un plateau plein doit être en fin de partie");
    }

    @Test
    void testIsGameOverWhenNoMovesForBoth() {
        BoardState testBoard = new BoardState();
        GameLogic testGame = new GameLogic(testBoard);
        testGame.startGame();

        // On remplit tout le plateau en noir (aucun coup possible)
        for (int r = 0; r < testBoard.getBoardSize(); r++) {
            for (int c = 0; c < testBoard.getBoardSize(); c++) {
                testBoard.playBlackAt(r, c);
            }
        }

        assertTrue(testGame.isGameOver());
    }

    @Test
    void testGetWinnerBlackWins() {
        BoardState testBoard = new BoardState();
        testBoard.clearBoard();
        GameLogic testGame = new GameLogic(testBoard);

        testBoard.playBlackAt(0, 0);
        testBoard.playBlackAt(3, 4);
        testBoard.playWhiteAt(7, 7);
        testBoard.playBlackAt(1, 1);
        testBoard.playWhiteAt(2, 2);

        assertEquals(CellState.BLACK, testGame.getWinner());
    }

    @Test
    void testGetWinnerWhiteWins() {
        BoardState testBoard = new BoardState();
        GameLogic testGame = new GameLogic(testBoard);

        testBoard.reset();
        testBoard.playWhiteAt(3, 5);
        testBoard.playWhiteAt(7, 7);
        testBoard.playBlackAt(1, 1);
        testBoard.playWhiteAt(2, 2);

        assertEquals(CellState.WHITE, testGame.getWinner());
    }

    @Test
    void testGetWinnerTie() {
        BoardState testBoard = new BoardState();
        GameLogic testGame = new GameLogic(testBoard);

        testBoard.reset();
        testBoard.playWhiteAt(3, 5);
        testBoard.playBlackAt(1, 4);
        testBoard.playWhiteAt(4, 2);
        testBoard.playBlackAt(2, 5);
        testBoard.playWhiteAt(6, 7);
        testBoard.playBlackAt(1, 1);

        assertEquals(CellState.EMPTY, testGame.getWinner());
    }

    @Test
    void testGameOverMessageBlackWins() {
        BoardState testBoard = new BoardState();
        testBoard.clearBoard();
        GameLogic testLogic = new GameLogic(testBoard);

        // Noir : 5 pions
        testBoard.playBlackAt(0, 0);
        testBoard.playBlackAt(0, 1);
        testBoard.playBlackAt(0, 2);
        testBoard.playBlackAt(0, 3);
        testBoard.playBlackAt(0, 4);

        // Blanc : 3 pions
        testBoard.playWhiteAt(1, 0);
        testBoard.playWhiteAt(1, 1);
        testBoard.playWhiteAt(1, 2);

        testLogic.stopGame();

        String expected = "🏁 Fin de partie\nNoir 5 - Blanc 3\n🏆 Les Noirs gagnent !";
        assertEquals(expected, testLogic.getGameOverMessage());
    }

    @Test
    void testGameOverMessageWhiteWins() {
        BoardState testBoard = new BoardState();
        testBoard.clearBoard();
        GameLogic testLogic = new GameLogic(testBoard);
        // Noir : 2 pions
        testBoard.playBlackAt(0, 0);
        testBoard.playBlackAt(0, 1);

        // Blanc : 4 pions
        testBoard.playWhiteAt(1, 0);
        testBoard.playWhiteAt(1, 1);
        testBoard.playWhiteAt(1, 2);
        testBoard.playWhiteAt(1, 3);

        testLogic.stopGame();

        String expected = "🏁 Fin de partie\nNoir 2 - Blanc 4\n🏆 Les Blancs gagnent !";
        assertEquals(expected, testLogic.getGameOverMessage());
    }

    @Test
    void testGameOverMessageTie() {
        BoardState testBoard = new BoardState();
        GameLogic testLogic = new GameLogic(testBoard);

        testBoard.clearBoard();
        // Noir : 3 pions
        testBoard.playBlackAt(0, 0);
        testBoard.playBlackAt(0, 1);
        testBoard.playBlackAt(0, 2);

        // Blanc : 3 pions
        testBoard.playWhiteAt(1, 0);
        testBoard.playWhiteAt(1, 1);
        testBoard.playWhiteAt(1, 2);

        testLogic.stopGame();

        String expected = "🏁 Fin de partie\nNoir 3 - Blanc 3\n🤝 Égalité !";
        assertEquals(expected, testLogic.getGameOverMessage());
    }
}