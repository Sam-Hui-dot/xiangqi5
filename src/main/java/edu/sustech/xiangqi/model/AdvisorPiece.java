package edu.sustech.xiangqi.model;

public class AdvisorPiece extends AbstractPiece {
    public AdvisorPiece(String name, int row, int col, boolean isRed) {
        super(name, row, col, isRed);
    }

    public boolean canMoveTo(int targetRow, int targetCol, ChessBoardModel model) {
        int currentRow = getRow();
        int currentCol = getCol();
        if (currentRow == targetRow && currentCol == targetCol) {
            return false;
        }
        int dr = Math.abs(targetRow - currentRow);
        int dc = Math.abs(targetCol - currentCol);
        if (dr != 1 || dc != 1) {
            return false;
        }
        if(!isInPalace(targetRow, targetCol)) {
            return false;
        }
        return true;
    }
    public boolean isInPalace(int row, int col) {
        if (isRed()) {
            return row >= 7 && row <= 9 && col >= 3 && col <= 5;
        } else {
            return row >= 0 && row <= 2 && col >= 3 && col <= 5;
        }
    }
}
