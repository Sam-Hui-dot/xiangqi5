package edu.sustech.xiangqi.model;

public class HorsePiece extends AbstractPiece {
    public HorsePiece(String name,int row,int col,boolean isRed) {
    super(name,row,col,isRed);
    }
    public  boolean canMoveTo(int targetRow, int targetCol, ChessBoardModel model) {
        int currentRow = getRow();
        int currentCol = getCol();
        if(currentRow==targetRow && currentCol==targetCol) {
            return false;
        }
        int dr = targetRow - currentRow;
        int dc = targetCol - currentCol;
        int absdr = Math.abs(dr);
        int absdc = Math.abs(dc);
        if(!((absdr==2 && absdc==1) || (absdr==1 && absdc==2))) {
            return false;
    }
        int legRow =currentRow;
        int legCol =currentCol;
        if(absdr==2 && absdc==1) {
            legRow = currentRow + dr / 2;
        } else if(absdr==1 && absdc==2) {
            legCol = currentCol + dc / 2;
        }
        if(model.getPieceAt(legRow,legCol)!=null) {
            return false;
        }
        return true;
    }

}
