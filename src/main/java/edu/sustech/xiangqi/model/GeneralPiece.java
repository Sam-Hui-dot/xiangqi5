package edu.sustech.xiangqi.model;

/**
 * 帅/将
 */
public class GeneralPiece extends AbstractPiece {

    public GeneralPiece(String name, int row, int col, boolean isRed) {
        super(name, row, col, isRed);
    }

    @Override
    public boolean canMoveTo(int targetRow, int targetCol, ChessBoardModel model) {
        int currentRow = getRow();
        int currentCol =getCol();
        if (targetRow == currentRow && targetCol == currentCol) {
            return false;
        }
        int dr = Math.abs(targetRow - currentRow);
        int dc = Math.abs(targetCol - currentCol);
        boolean oneStep=((dr==1 && dc==0)||(dr==0 && dc==1));
        if(!oneStep) {
            return false;
        }
        if(!isInsidePalace(targetRow,targetCol,this.isRed())) {
            return false;
        }
        return true;
    }
    public boolean isInsidePalace(int row, int col,boolean isRed) {
       if(col<3 || col>5) {
           return false;
       }
       if(isRed) {
           return row>=7 && row<=9;
       } else {
           return row>=0 && row<=2;
       }
    }
}
