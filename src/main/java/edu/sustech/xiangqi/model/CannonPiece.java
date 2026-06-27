package edu.sustech.xiangqi.model;

public class CannonPiece extends AbstractPiece {
    public CannonPiece(String name, int row, int col, boolean isRed) {super(name, row, col, isRed);}
    public boolean canMoveTo(int targetRow, int targetCol, ChessBoardModel model) {
        int currentRow = getRow();
        int currentCol = getCol();

        if (currentRow == targetRow && currentCol == targetCol) {
            return false;
        }


        boolean sameRow=(targetRow == currentRow);
        boolean sameCol=(targetCol == currentCol);
        if(!sameRow && !sameCol){
            return false;
        }
        int between=model.countPieceBetween(currentRow,currentCol,targetRow,targetCol);
        AbstractPiece targetPiece=model.getPieceAt(targetRow,targetCol);
        if(targetPiece!=null){
            return between==1;
        }else{
            return between==0;
        }




}
}
