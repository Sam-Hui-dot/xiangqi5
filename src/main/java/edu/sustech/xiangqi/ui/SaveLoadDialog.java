package edu.sustech.xiangqi.ui;

import edu.sustech.xiangqi.model.ChessBoardModel;
import edu.sustech.xiangqi.model.User;
import edu.sustech.xiangqi.controller.GameManager;
import javax.swing.*;
import java.awt.*;

public class SaveLoadDialog extends JDialog {
    private static final int SLOT_COUNT = 5;
    private boolean actionSuccess = false;


    public SaveLoadDialog(Frame owner, boolean isSaveMode, User user, ChessBoardModel model) {
        super(owner, isSaveMode ? "保存进度" : "读取进度", true);

        setSize(400, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel(isSaveMode ? "请选择保存位置" : "请选择读取位置", SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(titleLabel, BorderLayout.NORTH);

        //  中间按钮列表 网格
        JPanel slotsPanel = new JPanel(new GridLayout(SLOT_COUNT, 1, 10, 10));
        slotsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        String[] summaries = GameManager.getSaveSlotsSummary(user, SLOT_COUNT);
        for (int i = 0; i < SLOT_COUNT; i++) {
            final int slotIndex = i;
            JButton slotBtn = new JButton();
            slotBtn.setPreferredSize(new Dimension(0, 60));


            String status = summaries[i];
            String color = status.contains("【空】") ? "gray" : "#006400";

            slotBtn.setText("<html><b style='font-size:14px'>位置 " + (i + 1) + "</b> &nbsp;&nbsp; <span style='color:" + color + "'>" + status + "</span></html>");


            if (!isSaveMode && status.contains("【空】")) {
                slotBtn.setEnabled(false);
            }


            slotBtn.addActionListener(e -> {
                boolean success;
                if (isSaveMode) {

                    if (!status.contains("【空】")) {
                        int confirm = JOptionPane.showConfirmDialog(this, "该位置已有存档，确定覆盖吗？", "覆盖确认", JOptionPane.YES_NO_OPTION);
                        if (confirm != JOptionPane.YES_OPTION) return;
                    }
                    success = GameManager.saveGame(user, model, slotIndex);

                    if (success) JOptionPane.showMessageDialog(this, "保存成功！");
                    else JOptionPane.showMessageDialog(this, "保存失败！", "错误", JOptionPane.ERROR_MESSAGE);

                } else {

                    success = GameManager.loadGame(user, model, slotIndex);

                    if (success) JOptionPane.showMessageDialog(this, "读取成功！");
                    else
                        JOptionPane.showMessageDialog(this, "读取失败（文件可能损坏）！", "错误", JOptionPane.ERROR_MESSAGE);
                }

                if (success) {
                    actionSuccess = true;
                    dispose();
                }
            });

            slotsPanel.add(slotBtn);
        }

        add(slotsPanel, BorderLayout.CENTER);
    }



public boolean isActionSuccess() {
    return actionSuccess;
}
}


