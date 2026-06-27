package edu.sustech.xiangqi.ui;

import edu.sustech.xiangqi.controller.UserManager;
import edu.sustech.xiangqi.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;

public class LoginDialog extends JDialog {

    private boolean isLoginMode = true;
    private Point initialClick;


    private final KTextField userField;
    private final KPasswordField passField;
    private final KButton actionBtn;
    private final JLabel titleLabel;
    private final JLabel switchLabel;
    private final JLabel tipsLabel;

    private boolean loginSuccess = false;
    private User currentUser = null;


    private static final String BG_PATH = "images/login_bg.png";

    public LoginDialog(Frame parent) {
        super(parent, true);
        setUndecorated(true); // 去掉丑陋的边框
        setSize(400, 600);    // 固定大小
        setLocationRelativeTo(null);


        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));


        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                initialClick = e.getPoint(); // 记录鼠标按下的坐标
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {

                int thisX = getLocation().x;
                int thisY = getLocation().y;
                int xMoved = e.getX() - initialClick.x;
                int yMoved = e.getY() - initialClick.y;
                setLocation(thisX + xMoved, thisY + yMoved);
            }
        });


        BackgroundPanel bgPanel = new BackgroundPanel();
        bgPanel.setLayout(new BoxLayout(bgPanel, BoxLayout.Y_AXIS));

        setContentPane(bgPanel);


        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setOpaque(false);
        JLabel closeLabel = new JLabel("×");
        closeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        closeLabel.setForeground(new Color(100, 100, 100)); // 灰色叉号
        closeLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeLabel.setBorder(new EmptyBorder(10, 0, 0, 20)); // 位置微调
        closeLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.exit(0); // 关闭程序
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                closeLabel.setForeground(Color.RED); // 移入变红
            }
            @Override
            public void mouseExited(MouseEvent e) {
                closeLabel.setForeground(new Color(100, 100, 100)); // 移出变回灰
            }
        });
        topBar.add(closeLabel);
        bgPanel.add(topBar);


        bgPanel.add(Box.createVerticalStrut(150));


        titleLabel = new JLabel("登 录");
        titleLabel.setFont(new Font("楷体", Font.BOLD, 32));
        titleLabel.setForeground(new Color(60, 60, 60)); // 深灰色
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bgPanel.add(titleLabel);
        bgPanel.add(Box.createVerticalStrut(30));


        JPanel inputPanel = new JPanel();
        inputPanel.setOpaque(false);
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));

        userField = new KTextField("用 户 名");
        passField = new KPasswordField();

        Dimension fieldSize = new Dimension(280, 45);
        userField.setMaximumSize(fieldSize);
        passField.setMaximumSize(fieldSize);
        userField.setPreferredSize(fieldSize);
        passField.setPreferredSize(fieldSize);
        userField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passField.setAlignmentX(Component.CENTER_ALIGNMENT);

        inputPanel.add(userField);
        inputPanel.add(Box.createVerticalStrut(20));
        inputPanel.add(passField);

        bgPanel.add(inputPanel);
        bgPanel.add(Box.createVerticalStrut(20));

        actionBtn = new KButton("登  录");


        Dimension btnSize = new Dimension(280, 55);


        actionBtn.setPreferredSize(btnSize);
        actionBtn.setMaximumSize(btnSize);

        actionBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        actionBtn.addActionListener(e -> handleAction());
        bgPanel.add(actionBtn);
        bgPanel.add(Box.createVerticalStrut(20));


        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        bottomPanel.setOpaque(false);
        bgPanel.add(Box.createVerticalStrut(90));
        tipsLabel = new JLabel("没有账号？");
        tipsLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        tipsLabel.setForeground(new Color(80, 80, 80));

        switchLabel = new JLabel("注册账号");
        switchLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        switchLabel.setForeground(new Color(0, 100, 200));
        switchLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        switchLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { toggleMode(); }
        });

        JLabel guestLabel = new JLabel("游客登录");
        guestLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        guestLabel.setForeground(new Color(0, 100, 200));
        guestLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        guestLabel.setBorder(new EmptyBorder(0, 15, 0, 0));
        guestLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                loginSuccess = true;
                currentUser = null;
                dispose();
            }
        });

        bottomPanel.add(tipsLabel);
        bottomPanel.add(switchLabel);
        bottomPanel.add(guestLabel);

        bgPanel.add(bottomPanel);
        bgPanel.add(Box.createVerticalGlue());
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        if (isLoginMode) {
            titleLabel.setText("登 录");
            actionBtn.setText("登  录");
            tipsLabel.setText("没有账号？");
            switchLabel.setText("注册账号");
        } else {
            titleLabel.setText("注 册");
            actionBtn.setText("注  册");
            tipsLabel.setText("已有账号？");
            switchLabel.setText("直接登录");
        }
        repaint();
    }

    private void handleAction() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名和密码！");
            return;
        }

        if (isLoginMode) {
            User u = UserManager.login(user, pass);
            if (u != null) {
                loginSuccess = true;
                currentUser = u;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "用户名或密码错误！", "登录失败", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            int code = UserManager.register(user, pass);
            if (code == 0) {
                JOptionPane.showMessageDialog(this, "注册成功！请登录。");
                toggleMode();
                userField.setText(user);
                passField.setText("");
            } else if (code == 1) {
                JOptionPane.showMessageDialog(this, "该用户名已存在！", "注册失败", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "注册失败，请检查输入。", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isLoginSuccess() { return loginSuccess; }
    public User getCurrentUser() { return currentUser; }



    private static class BackgroundPanel extends JPanel {
        private final Image bgImage;
        public BackgroundPanel() {
            // 直接读取绝对路径，避免路径问题
            bgImage = new ImageIcon(BG_PATH).getImage();
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImage != null) {
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            } else {
                g.setColor(Color.LIGHT_GRAY);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Color.RED);
                g.drawString("背景图加载失败: " + BG_PATH, 20, 50);
            }
        }
    }

    private static class KTextField extends JTextField {
        private final String placeholder;
        public KTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setBorder(new EmptyBorder(10, 15, 10, 15));
            setFont(new Font("微软雅黑", Font.PLAIN, 16));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                g2.setColor(new Color(180, 180, 180));
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(placeholder, 15, y);
            }
            g2.dispose();
        }
    }

    private static class KPasswordField extends JPasswordField {
        public KPasswordField() {
            setOpaque(false);
            setBorder(new EmptyBorder(10, 15, 10, 15));
            setFont(new Font("微软雅黑", Font.PLAIN, 16));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            super.paintComponent(g);
            if (getPassword().length == 0 && !isFocusOwner()) {
                g2.setColor(new Color(180, 180, 180));
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString("密 码", 15, y);
            }
            g2.dispose();
        }
    }

    private static class KButton extends JButton {
        private boolean isHover = false;
        private boolean isPress = false;
        public KButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("微软雅黑", Font.BOLD, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { isHover = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { isHover = false; repaint(); }
                @Override
                public void mousePressed(MouseEvent e) { isPress = true; repaint(); }
                @Override
                public void mouseReleased(MouseEvent e) { isPress = false; repaint(); }
            });
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isPress) g2.setColor(new Color(30, 120, 200));
            else if (isHover) g2.setColor(new Color(70, 160, 240));
            else g2.setColor(new Color(50, 140, 225));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}