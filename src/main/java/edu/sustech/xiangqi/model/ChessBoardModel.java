package edu.sustech.xiangqi.model;

import java.util.ArrayList;
import java.util.List;

public class ChessBoardModel {
    private final List<AbstractPiece> pieces;
    private static final int ROWS = 10;
    private static final int COLS = 9;

    private final List<Move> moveHistory = new ArrayList<>();

    private boolean redTurn = true;
    private boolean gameOver = false;
    private Boolean winnerIsRed = null;

    public static final int MAX_TIME_SECONDS = 300;
    private int redTime = MAX_TIME_SECONDS;
    private int blackTime = MAX_TIME_SECONDS;


    public static final int MODE_DOUBLE = 0;
    public static final int MODE_EASY = 1;
    public static final int MODE_HARD = 2;
    public static final int MODE_MASTER = 3;

    private int gameMode = -1;

    public int getGameMode() { return gameMode; }
    public void setGameMode(int gameMode) { this.gameMode = gameMode; }

    public boolean isGameOver() { return gameOver; }
    public Boolean getWinnerIsRed() { return winnerIsRed; }
    public boolean isRedTurn() { return redTurn; }
    public int getRedTime(){ return redTime; }
    public int getBlackTime(){ return blackTime; }
    public static int getRows() { return ROWS; }
    public static int getCols() { return COLS; }
    public List<AbstractPiece> getPieces() { return pieces; }


    public boolean hasMoves() {
        return !moveHistory.isEmpty();
    }

    public static class Move {
        public AbstractPiece piece;
        public int srcRow, srcCol;
        public int destRow, destCol;
        public AbstractPiece eatenPiece;

        public Move(AbstractPiece piece, int srcRow, int srcCol, int destRow, int destCol, AbstractPiece eatenPiece) {
            this.piece = piece;
            this.srcRow = srcRow;
            this.srcCol = srcCol;
            this.destRow = destRow;
            this.destCol = destCol;
            this.eatenPiece = eatenPiece;
        }
    }

    public ChessBoardModel() {
        pieces = new ArrayList<>();
        initializePieces();
    }

    public void resetGame() {
        this.redTime = MAX_TIME_SECONDS;
        this.blackTime = MAX_TIME_SECONDS;
        this.gameOver = false;
        this.winnerIsRed = null;
        this.redTurn = true;
        this.moveHistory.clear();
        this.pieces.clear();
        initializePieces();
    }

    public void resetTime(){
        redTime = MAX_TIME_SECONDS;
        blackTime = MAX_TIME_SECONDS;
    }

    private void switchTurn() { redTurn = !redTurn; }

    public boolean tickTime() {
        if (gameOver) return false;
        if (redTurn) {
            redTime--;
            if (redTime <= 0) {
                gameOver = true;
                winnerIsRed = false;
                return true;
            }
        } else {
            blackTime--;
            if (blackTime <= 0) {
                gameOver = true;
                winnerIsRed = true;
                return true;
            }
        }
        return false;
    }

    private void initializePieces() {

        pieces.add(new GeneralPiece("將", 0, 4, false));
        pieces.add(new SoldierPiece("卒", 3, 0, false));
        pieces.add(new SoldierPiece("卒", 3, 2, false));
        pieces.add(new SoldierPiece("卒", 3, 4, false));
        pieces.add(new SoldierPiece("卒", 3, 6, false));
        pieces.add(new SoldierPiece("卒", 3, 8, false));
        pieces.add(new CannonPiece("炮", 2, 1, false));
        pieces.add(new CannonPiece("炮", 2, 7, false));
        pieces.add(new RookPiece("车", 0, 0, false));
        pieces.add(new RookPiece("车", 0, 8, false));
        pieces.add(new HorsePiece("马", 0, 1, false));
        pieces.add(new HorsePiece("马", 0, 7, false));
        pieces.add(new ElephantPiece("相", 0, 2, false));
        pieces.add(new ElephantPiece("相", 0, 6, false));
        pieces.add(new AdvisorPiece("士", 0, 3, false));
        pieces.add(new AdvisorPiece("士", 0, 5, false));


        pieces.add(new GeneralPiece("帅", 9, 4, true));
        pieces.add(new SoldierPiece("兵", 6, 0, true));
        pieces.add(new SoldierPiece("兵", 6, 2, true));
        pieces.add(new SoldierPiece("兵", 6, 4, true));
        pieces.add(new SoldierPiece("兵", 6, 6, true));
        pieces.add(new SoldierPiece("兵", 6, 8, true));
        pieces.add(new CannonPiece("炮", 7, 1, true));
        pieces.add(new CannonPiece("炮", 7, 7, true));
        pieces.add(new RookPiece("车", 9, 0, true));
        pieces.add(new RookPiece("车", 9, 8, true));
        pieces.add(new HorsePiece("马", 9, 1, true));
        pieces.add(new HorsePiece ("马", 9, 7, true));
        pieces.add(new ElephantPiece ("相", 9, 2, true));
        pieces.add(new ElephantPiece ("相", 9, 6, true));
        pieces.add(new AdvisorPiece ("士", 9, 3, true));
        pieces.add(new AdvisorPiece ("士", 9, 5, true));
    }

    public AbstractPiece getPieceAt(int row, int col) {
        for (AbstractPiece piece : pieces) {
            if (piece.getRow() == row && piece.getCol() == col) return piece;
        }
        return null;
    }

    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    public int countPieceBetween(int r1, int c1, int r2, int c2) {
        int count = 0;
        if(r1==r2){
            int row = r1;
            int startCol = Math.min(c1, c2)+1;
            int endCol = Math.max(c1, c2)-1;
            for(int col=startCol;col<=endCol;col++){
                if(getPieceAt(row,col)!=null) count++;
            }
        }else if(c1==c2){
            int col = c1;
            int startRow = Math.min(r1, r2)+1;
            int endRow =Math.max(r1, r2)-1;
            for(int row=startRow;row<=endRow;row++){
                if(getPieceAt(row,col)!=null) count++;
            }
        }
        return count;
    }

    private AbstractPiece findGeneral(boolean isRed){
        for (AbstractPiece piece : pieces) {
            if (piece instanceof GeneralPiece && piece.isRed() == isRed) return piece;
        }
        return null;
    }

    public boolean isKingInCheck(boolean redKing) {
        return isKingInCheck(redKing, null);
    }

    public boolean isKingInCheck(boolean redKing, AbstractPiece excludePiece) {
        AbstractPiece king = findGeneral(redKing);
        if (king == null) return false;
        int kingRow = king.getRow();
        int kingCol = king.getCol();
        for (AbstractPiece piece : pieces) {
            if (piece.isRed() == redKing || piece == excludePiece) continue;
            if (piece.canMoveTo(kingRow, kingCol, this)) return true;
        }
        return generalsFaceToFace();
    }

    public boolean generalsFaceToFace(){
        AbstractPiece redKing=findGeneral(true);
        AbstractPiece blackKing=findGeneral(false);
        if(redKing==null || blackKing==null)return false;
        if(redKing.getCol()!=blackKing.getCol())return false;
        int col=redKing.getCol();
        int StartRow=Math.min(redKing.getRow(),blackKing.getRow())+1;
        int EndRow=Math.max(redKing.getRow(),blackKing.getRow())-1;
        for(int row=StartRow;row<=EndRow;row++){
            if(getPieceAt(row,col)!=null) return false;
        }
        return true;
    }

    public boolean simulateMove(AbstractPiece piece, int newRow, int newCol) {
        int oldRow = piece.getRow();
        int oldCol = piece.getCol();
        AbstractPiece targetPiece = getPieceAt(newRow, newCol);
        boolean isTargetFoe = (targetPiece != null && targetPiece.isRed() != piece.isRed());
        if (!piece.canMoveTo(newRow, newCol, this) || (targetPiece != null && !isTargetFoe)) return false;

        piece.moveTo(newRow, newCol);
        boolean stillInCheck = isKingInCheck(piece.isRed(),targetPiece);
        piece.moveTo(oldRow,oldCol);
        return !stillInCheck;
    }

    public List<Move> getLegalMoves(boolean isRed) {
        List<Move> validMoves = new ArrayList<>();
        List<AbstractPiece> piecesCopy = new ArrayList<>(pieces);
        for (AbstractPiece piece : piecesCopy) {
            if (piece.isRed() != isRed) continue;
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (piece.getRow() == r && piece.getCol() == c) continue;
                    AbstractPiece target = getPieceAt(r, c);
                    if (target != null && target.isRed() == isRed) continue;
                    if (!piece.canMoveTo(r, c, this)) continue;
                    if (simulateMove(piece, r, c)) {
                        validMoves.add(new Move(piece, piece.getRow(), piece.getCol(), r, c, target));
                    }
                }
            }
        }
        return validMoves;
    }

    public boolean isCheckmate(boolean isRed) {
        return getLegalMoves(isRed).isEmpty();
    }

    public boolean movePiece(AbstractPiece piece, int newRow, int newCol) {
        if(gameOver) return false;
        if(piece.isRed()!= redTurn) return false;

        AbstractPiece targetPiece = getPieceAt(newRow, newCol);
        if(targetPiece !=null && targetPiece.isRed() == piece.isRed()) return false;
        if (!isValidPosition(newRow, newCol)) return false;
        if (!piece.canMoveTo(newRow, newCol, this)) return false;

        int oldRow=piece.getRow();
        int oldCol=piece.getCol();
        if(targetPiece!=null) pieces.remove(targetPiece);

        piece.moveTo(newRow, newCol);

        boolean inCheck = isKingInCheck(piece.isRed()) || generalsFaceToFace();
        if (inCheck) {
            piece.moveTo(oldRow, oldCol);
            if (targetPiece != null) pieces.add(targetPiece);
            return false;
        }
        Move move = new Move(piece, oldRow, oldCol, newRow, newCol, targetPiece);
        moveHistory.add(move);

        if(targetPiece!=null&&targetPiece instanceof GeneralPiece){
            gameOver=true;
            winnerIsRed=piece.isRed();
        }else {
            if (isCheckmate(!piece.isRed())) {
                gameOver = true;
                winnerIsRed = piece.isRed();
            }
        }
        if(!gameOver) switchTurn();
        return true;
    }


    public boolean undo() {
        if (moveHistory.isEmpty()) return false;

        Move lastMove = moveHistory.remove(moveHistory.size() - 1);
        lastMove.piece.moveTo(lastMove.srcRow, lastMove.srcCol);

        if (lastMove.eatenPiece != null) {
            pieces.add(lastMove.eatenPiece);
        }

        switchTurn();


        this.gameOver = false;
        this.winnerIsRed = null;
        return true;
    }

    public void surrender(boolean isRedSurrender) {
        this.gameOver = true;
        this.winnerIsRed = !isRedSurrender;
    }

    public String getGameData() {
        StringBuilder sb = new StringBuilder();
        sb.append("存档\n");
        sb.append(redTime).append(",").append(blackTime).append(",").append(gameMode).append("\n");
        for(Move move:moveHistory){
            sb.append(move.srcRow).append(",")
                    .append(move.srcCol).append(",")
                    .append(move.destRow).append(",")
                    .append(move.destCol).append("\n");
        }
        return sb.toString();
    }



    public void loadGameData(List<String> lines) {

        int backupRedTime = this.redTime;
        int backupBlackTime = this.blackTime;
        int backupGameMode = this.gameMode;
        boolean backupRedTurn = this.redTurn;
        boolean backupGameOver = this.gameOver;
        Boolean backupWinnerIsRed = this.winnerIsRed;

        List<AbstractPiece> backupPieces = new ArrayList<>(this.pieces);
        List<Move> backupMoveHistory = new ArrayList<>(this.moveHistory);

        try {

            if (lines == null || lines.isEmpty()) {
                throw new RuntimeException("存档数据为空");
            }


            resetGame();

            int i = 0;

            if (i < lines.size()) {
                i++;
            }


            if (i < lines.size()) {
                String line = lines.get(i++);
                String[] times = line.split(",");
                if (times.length == 3) {
                    this.redTime = Integer.parseInt(times[0]);
                    this.blackTime = Integer.parseInt(times[1]);
                    this.gameMode = Integer.parseInt(times[2]);
                } else {
                    throw new RuntimeException("时间行格式错误(缺少参数)");
                }
            }


            while (i < lines.size()) {
                String line = lines.get(i++);
                if (line.trim().isEmpty()) continue; // 跳过空行

                String[] parts = line.split(",");
                if (parts.length != 4) {

                    throw new RuntimeException("棋谱格式错误(列数不对) at line " + i);
                }


                int srcRow = Integer.parseInt(parts[0]);
                int srcCol = Integer.parseInt(parts[1]);
                int destRow = Integer.parseInt(parts[2]);
                int destCol = Integer.parseInt(parts[3]);

                AbstractPiece piece = getPieceAt(srcRow, srcCol);


                if (piece == null) {
                    throw new RuntimeException("非法存档：位置(" + srcRow + "," + srcCol + ")没有棋子");
                }


                if (!movePiece(piece, destRow, destCol)) {
                    throw new RuntimeException("非法移动：规则不允许该操作 at line " + i);
                }
            }

        } catch (Exception e) {

            this.redTime = backupRedTime;
            this.blackTime = backupBlackTime;
            this.gameMode = backupGameMode;
            this.redTurn = backupRedTurn;
            this.gameOver = backupGameOver;
            this.winnerIsRed = backupWinnerIsRed;

            this.pieces.clear();
            this.pieces.addAll(backupPieces);

            this.moveHistory.clear();
            this.moveHistory.addAll(backupMoveHistory);

            e.printStackTrace();
            throw new RuntimeException("读档失败，存档可能已损坏或被篡改");
        }
    }

    private AbstractPiece createPiece(String name, int row, int col, boolean isRed) {
        return null;
    }
}