package edu.sustech.xiangqi.model;

public class ElephantPiece extends AbstractPiece{
    public ElephantPiece(String name, int row, int col, boolean isRed) {super(name, row, col, isRed);}
    public boolean canMoveTo(int targetRow, int targetCol, ChessBoardModel model) {
        int currentRow =getRow();
        int currentCol =getCol();
        if(currentRow == targetRow && currentCol == targetCol){
            return false;
        }
        int absdr=Math.abs(targetRow - currentRow);
        int absdc=Math.abs(targetCol - currentCol);
        if(absdr!=2 || absdc!=2){
            return false;
        }
        if (isRed()){
            if(targetRow<5){
                return false;
            }
        }else {
            if(targetRow>4){
                return false;
            }
        }
        int dr=targetRow - currentRow;
        int dc=targetCol - currentCol;
        int r=currentRow + dr/2;
        int c=currentCol + dc/2;
        if(model.getPieceAt(r,c)!=null){
            return false;
        }
        return true;
    }


}
