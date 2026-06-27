package edu.sustech.xiangqi.ui;

import edu.sustech.xiangqi.model.ChessBoardModel;
import edu.sustech.xiangqi.model.AbstractPiece;
import edu.sustech.xiangqi.ai.FenUtils;
import edu.sustech.xiangqi.ai.PikafishEngine;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class ChessBoardPanel extends JPanel {
    private final ChessBoardModel model;
    private List<Point> legalMovePoints = new ArrayList<>();

    private double cellSize;
    private double marginX;
    private double marginY;
    private double pieceRadius;

    private boolean isRunning = false;
    private AbstractPiece selectedPiece = null;
    private JLabel statusLabel;

    private int lastSrcRow = -1, lastSrcCol = -1, lastDestRow = -1, lastDestCol = -1;

    private Image boardImage;
    private static final String BOARD_BG_PATH = "images/Board.png";

    private final Random random = new Random();



    public int getLastSrcRow() { return lastSrcRow; }
    public int getLastSrcCol() { return lastSrcCol; }
    public int getLastDestRow() { return lastDestRow; }
    public int getLastDestCol() { return lastDestCol; }
    public boolean hasLastMove() { return lastSrcRow != -1; }

    public void setStatusLabel(JLabel statusLabel) {
        this.statusLabel = statusLabel;
    }

    public void setGameRunning(boolean running) {
        this.isRunning = running;
        if (!running) {

            selectedPiece = null;
            legalMovePoints.clear();
            repaint();
        }
    }

    public boolean isRunning() { return isRunning; }

    public ChessBoardPanel(ChessBoardModel model) {
        this.model = model;
        setPreferredSize(new Dimension(600, 660));
        setOpaque(false);
        boardImage = new ImageIcon(BOARD_BG_PATH).getImage();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                calculateLayout();
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    private void calculateLayout() {
        double w = getWidth();
        double h = getHeight();

        double cellW = w / 10.0;
        double cellH = h / 11.0;

        cellSize = Math.min(cellW, cellH);
        if (cellSize < 10) cellSize = 10;

        pieceRadius = cellSize * 0.42;

        double boardPixelWidth = 8 * cellSize;
        double boardPixelHeight = 9 * cellSize;
        marginX = (w - boardPixelWidth) / 2.0;
        marginY = (h - boardPixelHeight) / 2.0;
    }

    public void updateStatusText() {
        if (statusLabel == null) return;
        if (model.isGameOver()) {
            statusLabel.setForeground(Color.BLACK);
            statusLabel.setText("<html><center>" + verticalText("游戏结束") + "</center></html>");
            return;
        }
        boolean isRedTurn = model.isRedTurn();
        boolean isCheck = model.isKingInCheck(isRedTurn);
        if (isCheck) {
            statusLabel.setForeground(Color.RED);
            String name = isRedTurn ? "红方" : "黑方";
            statusLabel.setText("<html><center>" + verticalText(name + "被将军！") + "</center></html>");
        } else if(isRunning) {
            statusLabel.setForeground(isRedTurn ? new Color(200, 30, 30) : Color.BLACK);
            String turnText = isRedTurn ? "红方" : "黑方";
            statusLabel.setText("<html><center>" + verticalText(turnText + "走棋") + "</center></html>");
        }
    }

    private String verticalText(String str) {
        StringBuilder sb = new StringBuilder();
        if (str.contains("<")) return str.replace("将军", "将<br>军");
        for (char c : str.toCharArray()) sb.append(c).append("<br>");
        return sb.toString();
    }

    private void handleMouseClick(int x, int y) {
        int currentMode = model.getGameMode();
        if (!isRunning) {
            if (model.isGameOver()) {
                JOptionPane.showMessageDialog(this, "游戏已结束，请点击【重开】！");
            } else if(currentMode==-1){
                JOptionPane.showMessageDialog(this, "请选择游戏模式");
            }else{
                JOptionPane.showMessageDialog(this,"请点击【开始/继续】按钮");
            }
            return;
        }

        int col = (int) Math.round((x - marginX) / cellSize);
        int row = (int) Math.round((y - marginY) / cellSize);

        if (!model.isValidPosition(row, col)) return;

        if (selectedPiece == null) {
            AbstractPiece piece = model.getPieceAt(row, col);
            if (piece != null) {
                if (piece.isRed() == model.isRedTurn()) {
                    selectedPiece = piece;
                    calculateLegalMoves();
                } else {
                    selectedPiece = null;
                    legalMovePoints.clear();
                }
            }
        } else {
            int oldRow = selectedPiece.getRow();
            int oldCol = selectedPiece.getCol();
            boolean moved = model.movePiece(selectedPiece, row, col);

            if (moved) {
                this.lastSrcRow = oldRow;
                this.lastSrcCol = oldCol;
                this.lastDestRow = row;
                this.lastDestCol = col;
                selectedPiece = null;
                legalMovePoints.clear();

                if (checkGameOver()) return;


                if (currentMode > 0 && !model.isRedTurn()) {
                    setGameRunning(false); // AI 思考时锁定
                    new Thread(() -> {
                        if (currentMode == ChessBoardModel.MODE_MASTER) {
                            String fen = FenUtils.toFen(model);
                            String bestMoveStr = PikafishEngine.getBestMove(fen, 1000);
                            SwingUtilities.invokeLater(() -> {
                                boolean success = doMasterAiMove(bestMoveStr);
                                if (!success) {
                                    doCustomAiMove(1); // 回退到困难模式
                                }
                                finishAiMove();
                            });
                        } else {
                            try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                            int difficulty = (currentMode == ChessBoardModel.MODE_EASY) ? 0 : 1;
                            SwingUtilities.invokeLater(() -> {
                                doCustomAiMove(difficulty);
                                finishAiMove();
                            });
                        }
                    }).start();
                }
            } else {
                AbstractPiece target = model.getPieceAt(row, col);
                if (target != null && target.isRed() == selectedPiece.isRed()) {
                    if (target == selectedPiece) {
                        selectedPiece = null;
                        legalMovePoints.clear();
                    } else {
                        selectedPiece = target;
                        calculateLegalMoves();
                    }
                }
            }
        }
        updateStatusText();
        repaint();
    }

    private void finishAiMove() {
        if (!model.isGameOver()) {
            setGameRunning(true);
        }
        updateStatusText();
        repaint();
        checkGameOver();
    }

    private boolean checkGameOver() {
        if (model.isGameOver()) {
            updateStatusText();
            this.paintImmediately(0, 0, getWidth(), getHeight());

            Boolean winnerIsRed = model.getWinnerIsRed();
            String msg;
            String title = "游戏结束";

            if (winnerIsRed == null) {
                msg = "和棋！";
            } else {
                boolean winner = winnerIsRed;
                boolean loser = !winner;
                String winnerName = winner ? "红方" : "黑方";
                boolean isCheckmate = model.isKingInCheck(loser);
                msg = winnerName + "获胜！\n";
                msg += isCheckmate ? "对手被将死 (绝杀)！" : "对手无子可动 (困毙)！";
            }

            JOptionPane.showMessageDialog(this, msg, title, JOptionPane.INFORMATION_MESSAGE);
            setGameRunning(false);
            return true;
        }
        return false;
    }

    private void calculateLegalMoves() {
        legalMovePoints.clear();
        if (selectedPiece == null) return;
        for (int row = 0; row < ChessBoardModel.getRows(); row++) {
            for (int col = 0; col < ChessBoardModel.getCols(); col++) {
                if (model.simulateMove(selectedPiece, row, col)) {
                    legalMovePoints.add(new Point(col, row));
                }
            }
        }
    }

    public void resetSelection() {
        this.selectedPiece = null;
        this.legalMovePoints.clear();
        this.lastSrcRow = -1;
        this.lastSrcCol = -1;
        this.lastDestRow = -1;
        this.lastDestCol = -1;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        calculateLayout();
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        drawBoard(g2d);
        drawPieces(g2d);
    }

    private void drawBoard(Graphics2D g) {
        double padding = cellSize * 0.6;
        double bgX = marginX - padding;
        double bgY = marginY - padding;
        double bgW = 8 * cellSize + 2 * padding;
        double bgH = 9 * cellSize + 2 * padding;

        if (boardImage != null) {
            g.drawImage(boardImage, (int) bgX, (int) bgY, (int) bgW, (int) bgH, this);
        } else {
            g.setColor(new Color(220, 179, 92));
            g.fill(new RoundRectangle2D.Double(bgX, bgY, bgW, bgH, 20, 20));
        }

        g.setColor(new Color(60, 40, 30));
        g.setStroke(new BasicStroke(2));

        for (int i = 0; i < ChessBoardModel.getRows(); i++) {
            double y = marginY + i * cellSize;
            g.draw(new Line2D.Double(marginX, y, marginX + (ChessBoardModel.getCols() - 1) * cellSize, y));
        }
        for (int i = 0; i < ChessBoardModel.getCols(); i++) {
            double x = marginX + i * cellSize;
            if (i == 0 || i == ChessBoardModel.getCols() - 1) {
                g.draw(new Line2D.Double(x, marginY, x, marginY + (ChessBoardModel.getRows() - 1) * cellSize));
            } else {
                g.draw(new Line2D.Double(x, marginY, x, marginY + 4 * cellSize));
                g.draw(new Line2D.Double(x, marginY + 5 * cellSize, x, marginY + (ChessBoardModel.getRows() - 1) * cellSize));
            }
        }

        g.setColor(new Color(60, 40, 30));
        g.setFont(new Font("楷体", Font.BOLD, (int) (cellSize * 0.6)));
        double riverY = marginY + 4 * cellSize + cellSize / 2.0;
        FontMetrics fm = g.getFontMetrics();
        g.drawString("楚河", (int) (marginX + cellSize * 2 - fm.stringWidth("楚河") / 2.0), (int) (riverY + fm.getAscent() / 2.0 - 5));
        g.drawString("汉界", (int) (marginX + cellSize * 6 - fm.stringWidth("汉界") / 2.0), (int) (riverY + fm.getAscent() / 2.0 - 5));

        if (hasLastMove()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(4));
            Color trackColor = new Color(200, 50, 50, 200);
            drawCornerBorders(g2, lastSrcCol, lastSrcRow, trackColor);
            drawCornerBorders(g2, lastDestCol, lastDestRow, trackColor);
            g2.dispose();
        }

        if (!legalMovePoints.isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (Point p : legalMovePoints) {
                double cx = marginX + p.x * cellSize;
                double cy = marginY + p.y * cellSize;
                AbstractPiece target = model.getPieceAt(p.y, p.x);
                if (target == null) {
                    g2.setColor(new Color(50, 50, 50, 100));
                    double r = cellSize / 6.0;
                    g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
                } else {
                    g2.setColor(new Color(200, 0, 0, 200));
                    g2.setStroke(new BasicStroke(3));
                    double r = pieceRadius + 5;
                    g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
                }
            }
            g2.dispose();
        }
    }

    private void drawPieces(Graphics2D g) {
        for (AbstractPiece piece : model.getPieces()) {
            double x = marginX + piece.getCol() * cellSize;
            double y = marginY + piece.getRow() * cellSize;
            boolean isSelected = (piece == selectedPiece);

            g.setColor(new Color(240, 220, 180));
            g.fill(new Ellipse2D.Double(x - pieceRadius, y - pieceRadius, pieceRadius * 2, pieceRadius * 2));

            g.setColor(new Color(100, 60, 40));
            g.setStroke(new BasicStroke(2));
            g.draw(new Ellipse2D.Double(x - pieceRadius, y - pieceRadius, pieceRadius * 2, pieceRadius * 2));
            g.setStroke(new BasicStroke(1));
            g.draw(new Ellipse2D.Double(x - pieceRadius + 4, y - pieceRadius + 4, pieceRadius * 2 - 8, pieceRadius * 2 - 8));

            if (isSelected) {
                drawCornerBorders(g, piece.getCol(), piece.getRow(), new Color(30, 144, 255));
            }

            if (piece.isRed()) g.setColor(new Color(200, 0, 0));
            else g.setColor(Color.BLACK);

            g.setFont(new Font("楷体", Font.BOLD, (int) (cellSize * 0.5)));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(piece.getName(), (int) (x - fm.stringWidth(piece.getName()) / 2.0), (int) (y + fm.getAscent() / 2.0 - 3));
        }
    }

    private void drawCornerBorders(Graphics2D g, int col, int row, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(3));
        double centerX = marginX + col * cellSize;
        double centerY = marginY + row * cellSize;
        double cornerSize = cellSize / 2.0;
        double lineLength = cellSize / 5.0;

        g.draw(new Line2D.Double(centerX - cornerSize, centerY - cornerSize, centerX - cornerSize + lineLength, centerY - cornerSize));
        g.draw(new Line2D.Double(centerX - cornerSize, centerY - cornerSize, centerX - cornerSize, centerY - cornerSize + lineLength));
        g.draw(new Line2D.Double(centerX + cornerSize, centerY - cornerSize, centerX + cornerSize - lineLength, centerY - cornerSize));
        g.draw(new Line2D.Double(centerX + cornerSize, centerY - cornerSize, centerX + cornerSize, centerY - cornerSize + lineLength));
        g.draw(new Line2D.Double(centerX - cornerSize, centerY + cornerSize, centerX - cornerSize + lineLength, centerY + cornerSize));
        g.draw(new Line2D.Double(centerX - cornerSize, centerY + cornerSize, centerX - cornerSize, centerY + cornerSize - lineLength));
        g.draw(new Line2D.Double(centerX + cornerSize, centerY + cornerSize, centerX + cornerSize - lineLength, centerY + cornerSize));
        g.draw(new Line2D.Double(centerX + cornerSize, centerY + cornerSize, centerX + cornerSize, centerY + cornerSize - lineLength));
    }

    public void startNewGame(int mode){
        model.setGameMode(mode);
        model.resetGame();
        resetSelection();
        updateStatusText();
        repaint();
    }
    public boolean isAiMode(){
        return model.getGameMode()>0;
    }

    private void doCustomAiMove(int difficulty) {
        List<ChessBoardModel.Move> allMoves = model.getLegalMoves(false);
        if (allMoves.isEmpty()) return;
        ChessBoardModel.Move bestMove = null;
        if (difficulty == 0) {
            Collections.shuffle(allMoves);
            bestMove = allMoves.get(0);
        } else {
            int maxScore = -1;
            List<ChessBoardModel.Move> bestCandidates = new ArrayList<>();
            for (ChessBoardModel.Move move : allMoves) {
                AbstractPiece target = model.getPieceAt(move.destRow, move.destCol);
                int score = 0;
                if (target != null) score = getPieceValue(target);
                if (score > maxScore) {
                    maxScore = score;
                    bestCandidates.clear();
                    bestCandidates.add(move);
                } else if (score == maxScore) {
                    bestCandidates.add(move);
                }
            }
            if (!bestCandidates.isEmpty()) bestMove = bestCandidates.get(random.nextInt(bestCandidates.size()));
        }
        if (bestMove != null) {
            model.movePiece(bestMove.piece, bestMove.destRow, bestMove.destCol);
            this.lastSrcRow = bestMove.srcRow;
            this.lastSrcCol = bestMove.srcCol;
            this.lastDestRow = bestMove.destRow;
            this.lastDestCol = bestMove.destCol;
        }
    }

    private int getPieceValue(AbstractPiece p) {
        switch (p.getName()) {
            case "將": case "帅": return 10000;
            case "车": return 90;
            case "炮": return 50;
            case "马": return 40;
            case "相": case "象": return 20;
            case "士": case "仕": return 20;
            case "兵": case "卒": return 10;
            default: return 0;
        }
    }

    private boolean doMasterAiMove(String bestMoveStr) {
        if (bestMoveStr == null || bestMoveStr.length() < 4) {
            return false;
        }
        int[] moveCoords = FenUtils.parseUcciMove(bestMoveStr);
        if (moveCoords == null) {
            return false;
        }
        int srcRow = moveCoords[0];
        int srcCol = moveCoords[1];
        int destRow = moveCoords[2];
        int destCol = moveCoords[3];

        AbstractPiece piece = model.getPieceAt(srcRow, srcCol);
        if (piece != null && piece.isRed() == model.isRedTurn()) {
            boolean moved = model.movePiece(piece, destRow, destCol);
            if (moved) {
                this.lastSrcRow = srcRow;
                this.lastSrcCol = srcCol;
                this.lastDestRow = destRow;
                this.lastDestCol = destCol;
                return true;
            }
        }
        return false;
    }
}