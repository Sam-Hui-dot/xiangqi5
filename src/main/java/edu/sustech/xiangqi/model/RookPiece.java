package edu.sustech.xiangqi.model;

public class RookPiece extends AbstractPiece {
    public RookPiece(String name, int row, int col, boolean isRed){
        super(name, row, col, isRed);
    }
    public boolean canMoveTo(int targetRow, int targetCol, ChessBoardModel model){
        int currentRow = getRow();
        int currentCol = getCol();
        if(targetRow == currentRow && targetCol == currentCol){
            return false;
        }
        boolean sameRow = targetRow == currentRow;
        boolean sameCol = targetCol == currentCol;
        int between=model.countPieceBetween(currentRow,currentCol,targetRow,targetCol);
        if(between!=0){
            return false;
        }
        if(!sameRow && !sameCol){
            return false;
        }
        return true;

    }

}
