package edu.sustech.xiangqi.ai;

import edu.sustech.xiangqi.model.AbstractPiece;
import edu.sustech.xiangqi.model.ChessBoardModel;

public class FenUtils {

    /**
     * 将当前的棋盘模型转换为标准的中国象棋 FEN 字符串
     */
    public static String toFen(ChessBoardModel model) {
        StringBuilder sb = new StringBuilder();

        for (int row = 0; row < ChessBoardModel.getRows(); row++) {
            int emptyCount = 0;
            for (int col = 0; col < ChessBoardModel.getCols(); col++) {
                AbstractPiece piece = model.getPieceAt(row, col);
                if (piece == null) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        sb.append(emptyCount);
                        emptyCount = 0;
                    }
                    sb.append(getPieceChar(piece));
                }
            }
            if (emptyCount > 0) {
                sb.append(emptyCount);
            }
            if (row < ChessBoardModel.getRows() - 1) {
                sb.append("/");
            }
        }

        // 走棋方: w 表示红方, b 表示黑方
        sb.append(model.isRedTurn() ? " w" : " b");
        sb.append(" - - 0 1");

        return sb.toString();
    }

    private static char getPieceChar(AbstractPiece piece) {
        String name = piece.getName();
        boolean isRed = piece.isRed();

        char c;
        switch (name) {
            case "帥": case "帅": case "將": case "将": c = 'k'; break;
            case "仕": case "士": c = 'a'; break;
            case "相": case "象": c = 'b'; break;
            case "馬": case "马": c = 'n'; break;
            case "車": case "车": c = 'r'; break;
            case "砲": case "炮": c = 'c'; break;
            case "兵": case "卒": c = 'p'; break;
            default: c = 'p'; break;
        }

        return isRed ? Character.toUpperCase(c) : Character.toLowerCase(c);
    }

    /**
     * 将 UCCI 的走法格式 (如 "h2e2" 或 "b0c2") 解析为数组 [srcRow, srcCol, destRow, destCol]
     */
    public static int[] parseUcciMove(String ucciMove) {
        if (ucciMove == null || ucciMove.length() < 4) {
            return null;
        }

        char srcFile = ucciMove.charAt(0);
        char srcRank = ucciMove.charAt(1);
        char destFile = ucciMove.charAt(2);
        char destRank = ucciMove.charAt(3);

        int srcCol = srcFile - 'a';
        int srcRow = 9 - (srcRank - '0');

        int destCol = destFile - 'a';
        int destRow = 9 - (destRank - '0');

        return new int[]{srcRow, srcCol, destRow, destCol};
    }
}
