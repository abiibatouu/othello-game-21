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
            for (int j = 0; i < boardSize; i++) {
                board[i+j*boardSize]=CellState.EMPTY;
            }
        }
    }

    public void initalConfiguration(){
        reset();
        playWhiteAt(3, 3);
        playWhiteAt(4,4);
        playBlackAt(3, 4);
        playBlackAt(4, 3);
    }
    
    public CellState cellStateAt(int i, int j){
        return board[i+j*boardSize];
    }
    public boolean isBlack(int i, int j) {
        return board[i+j*boardSize]==CellState.BLACK;
    }
    public boolean isWhite(int i, int j) {
        return board[i+j*boardSize]==CellState.WHITE;
    }
    
    public boolean isEmpty(int i, int j) {
        return board[i+j*boardSize]==CellState.EMPTY;
    }

    public boolean blackCanPlay(int i, int j) {
        return board[i+j*boardSize]==CellState.MAYBEBLACK;
    }

    public boolean whiteCanPlay(int i, int j) {
        return board[i+j*boardSize]==CellState.MAYBEWHITE;
    }

    public void playBlackAt(int i, int j) {
        board[i+j*boardSize]=CellState.BLACK;
    }

    public void playWhiteAt(int i, int j) {
       board[i+j*boardSize]=CellState.WHITE;
    }

    public void markAsPlayableBlack(int i, int j) {
       board[i+j*boardSize]=CellState.MAYBEBLACK;
    }

    public void markASPlayableWhite(int i, int j) {
       board[i+j*boardSize]=CellState.MAYBEWHITE;
    }

    public void markAllPlayableAsEmpty(){
        for (int i = 0; i < boardSize; i++) {
            for (int j = 0; i < boardSize; i++) {
                if (board[i+j*boardSize]==CellState.MAYBEBLACK || board[i+j*boardSize]==CellState.MAYBEWHITE){
                    board[i+j*boardSize]=CellState.EMPTY;
                }
            }
        }
    }
}


