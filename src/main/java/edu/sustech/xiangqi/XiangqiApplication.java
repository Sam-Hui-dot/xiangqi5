package edu.sustech.xiangqi;

import edu.sustech.xiangqi.model.ChessBoardModel;
import edu.sustech.xiangqi.model.User;
import edu.sustech.xiangqi.ui.ChessBoardPanel;
import edu.sustech.xiangqi.ui.LoginDialog;
import edu.sustech.xiangqi.ui.SaveLoadDialog;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class XiangqiApplication {
    private static javax.swing.Timer gameTimer;
    private static final String MAIN_BG_PATH = "images/Main.png";




    private static int currentSelectedMode = -1;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginDialog loginDialog = new LoginDialog(null);
            loginDialog.setVisible(true);
            if (loginDialog.isLoginSuccess()) {
                createAndShowGameWindow(loginDialog.getCurrentUser());
            } else {
                System.exit(0);
            }
        });
    }

    private static void createAndShowGameWindow(User currentUser) {
        JFrame frame = new JFrame("中国象棋 - " + (currentUser == null ? "游客" : currentUser.getUsername() + "欢迎您"));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);






        ChessBoardModel model = new ChessBoardModel();

        // 1. 背景
        BackgroundPanel mainPanel = new BackgroundPanel(MAIN_BG_PATH);
        mainPanel.setLayout(new BorderLayout());
        frame.setContentPane(mainPanel);

        // 2. 棋盘
        ChessBoardPanel boardPanel = new ChessBoardPanel(model);
        JPanel centerContainer = new JPanel(new GridBagLayout());
        centerContainer.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);
        centerContainer.add(boardPanel, gbc);
        mainPanel.add(centerContainer, BorderLayout.CENTER);

        // 3. 左侧时间 & 状态
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(190, 0));
        leftPanel.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel blackTimeLabel = createTimeLabel("黑方: 05:00", Color.BLACK);
        JPanel blackTimeContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        blackTimeContainer.setOpaque(false);
        blackTimeContainer.add(blackTimeLabel);
        leftPanel.add(blackTimeContainer, BorderLayout.NORTH);

        // 状态轴
        JPanel statusPaper = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(250, 240, 230, 220));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(139, 69, 19));
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };
        statusPaper.setOpaque(false);
        statusPaper.setBorder(new EmptyBorder(20, 10, 20, 10));

        JLabel statusLabel = new JLabel("<html><center>请<br>先<br>选<br>择<br>模<br>式</html>");
        statusLabel.setFont(new Font("楷体", Font.BOLD, 48));
        statusLabel.setForeground(new Color(80, 40, 20));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusPaper.add(statusLabel);

        JPanel statusWrapper = new JPanel(new GridBagLayout());
        statusWrapper.setOpaque(false);
        statusWrapper.add(statusPaper);
        leftPanel.add(statusWrapper, BorderLayout.CENTER);
        mainPanel.add(leftPanel, BorderLayout.WEST);

        // 4. 按钮面板
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(200, 0));
        rightPanel.setBorder(new EmptyBorder(20, 10, 20, 20));

        JLabel redTimeLabel = createTimeLabel("红方: 05:00", new Color(200, 30, 30));
        JPanel redTimeContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        redTimeContainer.setOpaque(false);
        redTimeContainer.add(redTimeLabel);
        rightPanel.add(redTimeContainer, BorderLayout.SOUTH);

        JPanel buttonBox = new JPanel(new GridLayout(7, 1, 0, 15));
        buttonBox.setOpaque(false);
        JPanel buttonContainer = new JPanel(new GridBagLayout());
        buttonContainer.setOpaque(false);

        // 按钮定义
        JButton startBtn = createGlassButton("开 始");
        JButton saveBtn = createGlassButton("存 档");
        JButton loadBtn = createGlassButton("读 档");
        JButton undoBtn = createGlassButton("悔 棋");
        JButton surrenderBtn = createGlassButton("认 输");
        JButton restartBtn = createGlassButton("重 开");
        JButton modeBtn = createGlassButton("选择模式");


        // 模式菜单
        JPopupMenu modeMenu = new JPopupMenu();
        modeMenu.setFont(new Font("楷体", Font.BOLD, 20));

        Runnable switchMode = () -> {
            String txt = "选择模式";
            if (currentSelectedMode == 0) txt = "双人对战";
            else if (currentSelectedMode == 1) txt = "简单模式";
            else if (currentSelectedMode == 2) txt = "困难模式";
            else if (currentSelectedMode == 3) txt = "大师模式";

            modeBtn.setText(txt);
            boardPanel.startNewGame(currentSelectedMode);
            resetUIState(startBtn, redTimeLabel, blackTimeLabel, boardPanel);
            statusLabel.setText("<html><center>请<br>点<br>击<br>开<br>始</html>");
        };

        java.util.function.BiConsumer<String, Integer> addModeItem = (name, modeCode) -> {
            JMenuItem item = new JMenuItem(name);
            item.setFont(new Font("楷体", Font.PLAIN, 18));
            item.addActionListener(e -> {
                if (model.hasMoves()) {
                    int confirm = JOptionPane.showConfirmDialog(frame,
                            "当前对局未结束，切换模式将丢失未存档的进度！\n确定要切换吗？",
                            "切换模式警告", JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) return;
                }
                currentSelectedMode = modeCode;
                switchMode.run();
                JOptionPane.showMessageDialog(frame, "已切换为：" + name);
            });
            modeMenu.add(item);
        };

        addModeItem.accept("双人对战", 0);
        addModeItem.accept("简单模式 (人机)", 1);
        addModeItem.accept("困难模式 (人机)", 2);
        addModeItem.accept("大师模式 (皮卡鱼 AI)", 3);

        modeBtn.addActionListener(e -> modeMenu.show(modeBtn, 0, modeBtn.getHeight()));

        buttonBox.add(modeBtn);
        buttonBox.add(startBtn);
        buttonBox.add(saveBtn);
        buttonBox.add(loadBtn);
        buttonBox.add(undoBtn);
        buttonBox.add(surrenderBtn);
        buttonBox.add(restartBtn);


        buttonContainer.add(buttonBox);
        rightPanel.add(buttonContainer, BorderLayout.CENTER);
        mainPanel.add(rightPanel, BorderLayout.EAST);

        boardPanel.setStatusLabel(statusLabel);

        // 计时器
        gameTimer = new javax.swing.Timer(1000, e -> {
            if (model.isGameOver()) {
                ((javax.swing.Timer) e.getSource()).stop();
                startBtn.setText("已结束");
                startBtn.setEnabled(false);
                return;
            }
            boolean timeOut = model.tickTime();
            redTimeLabel.setText(String.format("红方: %02d:%02d", model.getRedTime() / 60, model.getRedTime() % 60));
            blackTimeLabel.setText(String.format("黑方: %02d:%02d", model.getBlackTime() / 60, model.getBlackTime() % 60));

            if (timeOut) {
                boardPanel.updateStatusText();
                boardPanel.repaint();
                JOptionPane.showMessageDialog(frame, "超时判负！");
                ((javax.swing.Timer) e.getSource()).stop();
            }
        });

        // 1. 开始/暂停/继续
        startBtn.addActionListener(e -> {
            if (currentSelectedMode == -1) {
                JOptionPane.showMessageDialog(frame, "请先点击【选择模式】开始游戏！");
                return;
            }
            if (model.isGameOver()) return;

            if (gameTimer.isRunning()) {
                gameTimer.stop();
                boardPanel.setGameRunning(false);
                startBtn.setText("继 续");
                JOptionPane.showMessageDialog(frame, "游戏已暂停");
            } else {
                gameTimer.start();
                boardPanel.setGameRunning(true);
                boardPanel.updateStatusText();
                startBtn.setText("暂 停");
            }
        });

        // 2. 存档
        saveBtn.addActionListener(e -> {
            if (currentUser == null) {
                JOptionPane.showMessageDialog(frame, "游客模式无法存档");
                return;
            }
            if (currentSelectedMode == -1) {
                JOptionPane.showMessageDialog(frame, "没选模式，无法存档！");
                return;
            }
            if (!model.hasMoves()) {
                JOptionPane.showMessageDialog(frame, "还没开始游戏，无法存档！");
                return;
            }
            SaveLoadDialog dialog = new SaveLoadDialog(frame, true, currentUser, model);
            dialog.setVisible(true);
        });

        // 3. 读档
        loadBtn.addActionListener(e -> {
            if (currentUser == null) {
                JOptionPane.showMessageDialog(frame, "游客无存档");
                return;
            }
            if (gameTimer.isRunning()) {
                gameTimer.stop();
                startBtn.setText("继 续");
                boardPanel.setGameRunning(false);
            }
            SaveLoadDialog dialog = new SaveLoadDialog(frame, false, currentUser, model);
            dialog.setVisible(true);

            if (dialog.isActionSuccess()) {
                boardPanel.resetSelection();
                boardPanel.repaint();
                boardPanel.updateStatusText();

                redTimeLabel.setText(String.format("红方: %02d:%02d", model.getRedTime() / 60, model.getRedTime() % 60));
                blackTimeLabel.setText(String.format("黑方: %02d:%02d", model.getBlackTime() / 60, model.getBlackTime() % 60));

                currentSelectedMode = model.getGameMode();
                if (currentSelectedMode == 0) modeBtn.setText("双人对战");
                else if (currentSelectedMode == 1) modeBtn.setText("简单模式");
                else if (currentSelectedMode == 2) modeBtn.setText("困难模式");
                else if (currentSelectedMode == 3) modeBtn.setText("大师模式");

                startBtn.setText("继 续");
                startBtn.setEnabled(true);

                JOptionPane.showMessageDialog(frame, "读档成功！点击【继续】开始游戏。");
            }
        });

        undoBtn.addActionListener(e -> {
            if (currentSelectedMode == -1 || !model.hasMoves() || model.isGameOver()) {
                JOptionPane.showMessageDialog(frame, "无法悔棋");
                return;
            }

            boolean isAi = (currentSelectedMode > 0);
            boolean success = false;

            if (isAi) {
                if (model.undo()) {
                    model.undo();
                    success = true;
                }
            } else {
                success = model.undo();
            }

            if (success) {
                boardPanel.resetSelection();
                boardPanel.updateStatusText();
                boardPanel.repaint();

                boardPanel.setGameRunning(false);
                if (gameTimer.isRunning()) gameTimer.stop();

                startBtn.setText("继 续");
                startBtn.setEnabled(true);

            } else {
                JOptionPane.showMessageDialog(frame, "无法悔棋");
            }
        });

        // 5. 认输
        surrenderBtn.addActionListener(e -> {
            if (currentSelectedMode == -1) {
                JOptionPane.showMessageDialog(frame, "还没选模式呢，请先选择模式！");
                return;
            }
            if (!model.isGameOver() && JOptionPane.showConfirmDialog(frame, "确定认输？", "认输", JOptionPane.YES_NO_OPTION) == 0) {
                model.surrender(model.isRedTurn());
                boardPanel.repaint();
                boardPanel.updateStatusText();
                if (gameTimer != null) gameTimer.stop();
                boardPanel.setGameRunning(false);
                startBtn.setText("已结束");
                startBtn.setEnabled(false);
            }
        });

        // 6. 重开
        restartBtn.addActionListener(e -> {
            if (currentSelectedMode == -1) {
                JOptionPane.showMessageDialog(frame, "还没选模式呢，请先选择模式！");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(frame,
                    "确定要重新开始吗？当前未存档的进度将丢失！",
                    "重开确认", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boardPanel.startNewGame(currentSelectedMode);
                resetUIState(startBtn, redTimeLabel, blackTimeLabel, boardPanel);
                statusLabel.setForeground(new Color(80, 40, 20));
                statusLabel.setText("<html><center>请<br>点<br>击<br>开<br>始</html>");
                JOptionPane.showMessageDialog(frame, "游戏已重置，点击【开始】！");
            }
        });



        boardPanel.setGameRunning(false);
        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void resetUIState(JButton startBtn, JLabel redTime, JLabel blackTime, ChessBoardPanel boardPanel) {
        if (gameTimer.isRunning()) {
            gameTimer.stop();
        }
        boardPanel.setGameRunning(false);
        startBtn.setText("开 始");
        startBtn.setEnabled(true);
        redTime.setText("红方: 05:00");
        blackTime.setText("黑方: 05:00");
        boardPanel.repaint();
    }

    private static JLabel createTimeLabel(String text, Color color) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setFont(new Font("Microsoft YaHei", Font.BOLD, 22));
        label.setForeground(color);
        label.setOpaque(false);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        return label;
    }

    private static JButton createGlassButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bgColor = new Color(250, 240, 230, 230);
                if (getModel().isPressed()) bgColor = new Color(222, 184, 135, 230);
                else if (getModel().isRollover()) bgColor = new Color(255, 250, 240, 255);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(new Color(139, 69, 19));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("楷体", Font.BOLD, 24));
        btn.setForeground(new Color(80, 40, 20));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 60));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    static class BackgroundPanel extends JPanel {
        private Image bgImage;

        public BackgroundPanel(String path) {
            bgImage = new ImageIcon(path).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImage != null) {
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }
}