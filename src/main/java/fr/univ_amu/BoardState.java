package fr.univ_amu;

import fr.univ_amu.m1info.CellState;

public class BoardState implements IBoardState {
    final int boardSize = 8;
    private CellState[] board= new CellState[boardSize*boardSize];

    public BoardState(){
        reset();
    }

    public int getBoardSize(){ return boardSize;}

    public void reset(){
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                board[i*boardSize+j]=CellState.EMPTY;
            }
        }
    }

    public void initialConfiguration(){
        reset();
        playWhiteAt(3, 3);
        playWhiteAt(4,4);
        playBlackAt(3, 4);
        playBlackAt(4, 3);
    }
    
    public CellState cellStateAt(int i, int j){
        return board[i*boardSize+j];
    }
    public boolean isBlack(int i, int j) {
        return board[i*boardSize+j]==CellState.BLACK;
    }
    public boolean isWhite(int i, int j) {
        return board[i*boardSize+j]==CellState.WHITE;
    }
    
    public boolean isEmpty(int i, int j) {
        return board[i*boardSize+j]==CellState.EMPTY;
    }

    public boolean blackCanPlay(int i, int j) {
        return board[i*boardSize+j]==CellState.MAYBEBLACK;
    }

    public boolean whiteCanPlay(int i, int j) {
        return board[i*boardSize+j]==CellState.MAYBEWHITE;
    }

    public void playBlackAt(int i, int j) {
        board[i*boardSize+j]=CellState.BLACK;
    }

    public void playWhiteAt(int i, int j) {
       board[i*boardSize+j]=CellState.WHITE;
    }

    public void markAsPlayableBlack(int i, int j) {
       board[i*boardSize+j]=CellState.MAYBEBLACK;
    }

    public void markAsPlayableWhite(int i, int j) {
       board[i*boardSize+j]=CellState.MAYBEWHITE;
    }

    public void markAllPlayableAsEmpty(){
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; j < boardSize; j++) {
                if (board[i*boardSize+j]==CellState.MAYBEBLACK || board[i*boardSize+j]==CellState.MAYBEWHITE){
                    board[i*boardSize+j]=CellState.EMPTY;
                }
            }
        }
    }
}


