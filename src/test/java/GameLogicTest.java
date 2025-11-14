import fr.univ_amu.BoardState;
import fr.univ_amu.GameLogic;
import fr.univ_amu.IBoardState;
import fr.univ_amu.m1info.CellState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameLogicTest {

    private IBoardState board;
    private GameLogic game;

    @BeforeEach
    void setUp() {
        board = new BoardState();
        game  = new GameLogic(board);
        game.startGame();   // configuration initiale + coups jouables calculés
    }

    // ============= 20A : savoir si une case est jouable ou non =============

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
        assertEquals(4, count,
                "Au début, Noir doit avoir exactement 4 coups jouables (20A).");
    }

    @Test
    void t20A_initialKnownMovesForBlackArePlayableAndOthersAreNot() {
        // Coups jouables standards en début de partie
        assertTrue(game.isValidMove(2, 3, CellState.BLACK));
        assertTrue(game.isValidMove(3, 2, CellState.BLACK));
        assertTrue(game.isValidMove(4, 5, CellState.BLACK));
        assertTrue(game.isValidMove(5, 4, CellState.BLACK));

        // Une case clairement non jouable en début de partie
        assertFalse(game.isValidMove(0, 0, CellState.BLACK));
    }

    // ============= 20B : placer le pion uniquement si le coup est valide =============

    @Test
    void t20B_validMoveReallyPlacesDisc() {
        boolean played = game.playMove(2, 3);   // coup valide pour Noir
        assertTrue(played, "Un coup valide doit être joué (playMove == true).");
        assertEquals(CellState.BLACK, board.cellStateAt(2, 3),
                "Le pion noir doit être posé en (2,3) (20B).");
    }

    @Test
    void t20B_invalidMoveDoesNotModifyBoard() {
        CellState before = board.cellStateAt(0, 0); // normalement EMPTY
        boolean played   = game.playMove(0, 0);     // coup invalide

        assertFalse(played, "Un coup invalide doit être refusé (playMove == false).");
        assertEquals(before, board.cellStateAt(0, 0),
                "La case (0,0) ne doit pas changer après un coup invalide (20B).");
    }

    // ============= 20C : retourner les pions pris en sandwich =============

    @Test
    void t20C_verticalCaptureFlipsWhiteDisc() {
        // Avant : (3,3) est BLANC dans la config initiale
        assertEquals(CellState.WHITE, board.cellStateAt(3, 3));

        // Noir joue en (2,3) : doit retourner (3,3)
        boolean played = game.playMove(2, 3);
        assertTrue(played);

        assertEquals(CellState.BLACK, board.cellStateAt(2, 3));
        assertEquals(CellState.BLACK, board.cellStateAt(3, 3),
                "Le pion blanc (3,3) doit être retourné noir (20C).");
    }

    @Test
    void t20C_horizontalCaptureFlipsWhiteDisc() {
        // On repart proprement
        board = new BoardState();
        game  = new GameLogic(board);
        game.startGame();

        // Avant : (3,3) est BLANC
        assertEquals(CellState.WHITE, board.cellStateAt(3, 3));

        // Noir joue en (3,2) : doit retourner (3,3)
        boolean played = game.playMove(3, 2);
        assertTrue(played);

        assertEquals(CellState.BLACK, board.cellStateAt(3, 2));
        assertEquals(CellState.BLACK, board.cellStateAt(3, 3),
                "Le pion blanc (3,3) doit être retourné noir en capture horizontale (20C).");
    }

    // ============= 20D : si un joueur ne peut pas jouer, l’autre continue =============

    /**
     * Test "simple" 20D : après un coup valide de Noir en début de partie,
     * Blanc a encore des coups → la partie continue et c'est bien à Blanc de jouer.
     * Ça vérifie la partie "l'autre continue" de 20D.
     */
    @Test
    void t20D_turnGoesToOtherPlayerIfHeHasMoves() {
        assertEquals(CellState.BLACK, game.getCurrentPlayer(),
                "Au début, c'est à Noir de jouer.");

        boolean played = game.playMove(2, 3);  // coup valide de Noir
        assertTrue(played);

        // 20D : Blanc prend la main (et la partie n'est pas arrêtée)
        assertTrue(game.isGameStarted(), "La partie doit toujours être en cours.");
        assertEquals(CellState.WHITE, game.getCurrentPlayer(),
                "Après un coup de Noir, c'est à Blanc de jouer (20D : l'autre continue).");
    }

    /**
     * Squelette de test pour le cas "aucun coup possible" (à compléter quand
     * vous aurez choisi une configuration de plateau de fin de partie) :
     *
     *  - construire un plateau où currentPlayer a un dernier coup valide,
     *    mais après ce coup, aucun des deux joueurs n'a de coup possible.
     *  - vérifier que game.isGameStarted() == false.
     *
     *  Ce test dépend d'une configuration précise de BoardState,
     *  donc il est laissé à adapter par votre équipe.
     */
    // @Test
    // void t20D_whenNoPlayerHasMove_gameStops() {
    //     // TODO : construire une position de fin de partie spécifique
    //     // board.reset();
    //     // board.playBlackAt(...);
    //     // board.playWhiteAt(...);
    //     // etc.
    //
    //     // game = new GameLogic(board);
    //     // forcer un état de "partie en cours" si besoin, puis jouer le dernier coup :
    //     // boolean played = game.playMove(lastRow, lastCol);
    //     // assertTrue(played);
    //     //
    //     // assertFalse(game.isGameStarted(),
    //     //         "Si aucun joueur n'a de coup possible, la partie doit être terminée (20D).");
    // }
}
