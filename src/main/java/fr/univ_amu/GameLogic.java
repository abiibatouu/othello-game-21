package fr.univ_amu;

import fr.univ_amu.m1info.CellState;

public class GameLogic {
    
    // État du jeu
    private final IBoardState board;
    private boolean gameStarted;
    private CellState currentPlayer;
    
    // Directions pour parcourir le plateau 
    private static final int[][] DIRECTIONS = {
        {-1, -1}, {-1, 0}, {-1, 1},  // Nord-Ouest, Nord, Nord-Est
        {0, -1},           {0, 1},   // Ouest, Est
        {1, -1},  {1, 0},  {1, 1}    // Sud-Ouest, Sud, Sud-Est
    };
    
 
    public GameLogic(IBoardState board) {
        this.board = board;
        this.gameStarted = false;
        this.currentPlayer = CellState.BLACK; // Noir commence toujours
    }
    

    public void startGame() {
        gameStarted = true;
        currentPlayer = CellState.BLACK;
        board.reset();
        board.initialConfiguration();
        
        // Debug : afficher l'état du plateau après initialisation
        System.out.println("=== GAME STARTED ===");
        System.out.println("Current player: " + currentPlayer);
        System.out.println("Board state after initialization:");
        for (int row = 0; row < board.getBoardSize(); row++) {
            for (int col = 0; col < board.getBoardSize(); col++) {
                CellState state = board.cellStateAt(row, col);
                if (state != CellState.EMPTY) {
                    System.out.println("  (" + row + "," + col + ") = " + state);
                }
            }
        }
        
        updatePlayableCells();
        System.out.println("Valid moves calculated for BLACK");
    }
    

    public boolean isGameStarted() {
        return gameStarted;
    }
    

    public CellState getCurrentPlayer() {
        return currentPlayer;
    }
    
    public IBoardState getBoard() {
        return board;
    }
    

    public void stopGame() {
        gameStarted = false;
    }
  
    public void resetGame() {
        gameStarted = false;
        currentPlayer = CellState.BLACK;
        board.reset();
    }
    
   
    public boolean isValidMove(int row, int col, CellState player) {
        // Vérification des limites du plateau
        if (row < 0 || row >= board.getBoardSize() || col < 0 || col >= board.getBoardSize()) {
            return false;
        }
        
        // La case doit être vide OU marquée comme jouable pour ce joueur
        CellState cellState = board.cellStateAt(row, col);
        if (!board.isEmpty(row, col) && 
            !((player == CellState.BLACK && cellState == CellState.MAYBEBLACK) ||
              (player == CellState.WHITE && cellState == CellState.MAYBEWHITE))) {
            return false;
        }
        
        for (int[] direction : DIRECTIONS) {
            if (wouldCapture(row, col, direction[0], direction[1], player)) {
                return true;
            }
        }
        
        return false;
    }
    

    private boolean wouldCapture(int row, int col, int deltaRow, int deltaCol, CellState player) {
        int currentRow = row + deltaRow;
        int currentCol = col + deltaCol;
        boolean foundOpponent = false;
        
        System.out.println("  Checking direction (" + deltaRow + "," + deltaCol + ") from (" + row + "," + col + ")");
        
         while (currentRow >= 0 && currentRow < board.getBoardSize() && 
               currentCol >= 0 && currentCol < board.getBoardSize()) {
            
            CellState currentCell = board.cellStateAt(currentRow, currentCol);
            System.out.println("    Position (" + currentRow + "," + currentCol + ") = " + currentCell);
            
             if (currentCell == CellState.EMPTY || 
                currentCell == CellState.MAYBEBLACK || 
                currentCell == CellState.MAYBEWHITE) {
                System.out.println("    Found empty cell, no capture");
                return false;
            }
            
            if ((player == CellState.BLACK && currentCell == CellState.WHITE) ||
                (player == CellState.WHITE && currentCell == CellState.BLACK)) {
                foundOpponent = true;
                System.out.println("    Found opponent piece");
            }
            else if (currentCell == player) {
                System.out.println("    Found same player piece, foundOpponent=" + foundOpponent);
                return foundOpponent;
            }
            
            currentRow += deltaRow;
            currentCol += deltaCol;
        }
        
       System.out.println("    Out of board, no capture");
        return false;
    }
    
   public void updatePlayableCells() {
        board.markAllPlayableAsEmpty();
        
        for (int row = 0; row < board.getBoardSize(); row++) {
            for (int col = 0; col < board.getBoardSize(); col++) {
                if (isValidMove(row, col, currentPlayer)) {
                    // Marquer la case comme jouable pour le joueur actuel
                    if (currentPlayer == CellState.BLACK) {
                        board.markAsPlayableBlack(row, col);
                    } else {
                        board.markAsPlayableWhite(row, col);
                    }
                }
            }
        }
    }
    
    
    public boolean playMove(int row, int col) {
        System.out.println("=== PLAY MOVE ATTEMPT ===");
        System.out.println("Position: (" + row + ", " + col + ")");
        System.out.println("Current player: " + currentPlayer);
        System.out.println("Game started: " + gameStarted);
        
        // Vérifier que la partie est démarrée
        if (!gameStarted) {
            System.out.println("Game not started!");
            return false;
        }
        
       boolean valid = isValidMove(row, col, currentPlayer);
        System.out.println("Move valid: " + valid);
        
        if (!valid) {
            return false; // Coup invalide : aucune modification du plateau
        }
        
        if (currentPlayer == CellState.BLACK) {
            board.playBlackAt(row, col);
        } else {
            board.playWhiteAt(row, col);
        }
        
    
        // Changer de joueur
        switchPlayer();
        
        // Mettre à jour les cases jouables pour le nouveau joueur
        updatePlayableCells();
        
        return true; // Coup joué avec succès
    }
    
    /**
     * Change de joueur actuel
     */
    private void switchPlayer() {
        currentPlayer = (currentPlayer == CellState.BLACK) ? CellState.WHITE : CellState.BLACK;
    }
}
