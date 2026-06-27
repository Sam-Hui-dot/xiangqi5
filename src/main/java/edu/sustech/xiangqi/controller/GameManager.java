package edu.sustech.xiangqi.controller;

import edu.sustech.xiangqi.model.ChessBoardModel;
import edu.sustech.xiangqi.model.User;

import java.io.*;
import java.nio.file.Files;
import java.util.List;

public class GameManager {
    private static final String SAVE_DIR = "saves";
    static{
        File dir = new File(SAVE_DIR);
        if(!dir.exists()){
            dir.mkdirs();
        }
    }

    public static boolean saveGame(User user, ChessBoardModel model,int slotIndex) {
        if (user == null) return false;


        String fileName = String.format("%s/%s_save_%d.txt", SAVE_DIR, user.getUsername(), slotIndex);
        String data = model.getGameData();

        try (FileWriter fw = new FileWriter(fileName);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.print(data);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }


    public static boolean loadGame(User user, ChessBoardModel model,int slotIndex) {
        if (user == null) return false;

        String fileName = String.format("%s/%s_save_%d.txt", SAVE_DIR, user.getUsername(), slotIndex);
        File file = new File(fileName);
        if (!file.exists()) return false;

        try {

            List<String> lines = Files.readAllLines(file.toPath());
            model.loadGameData(lines);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public static String[] getSaveSlotsSummary(User user, int totalSlots) {
        String[] summaries = new String[totalSlots];
        if (user == null) return summaries;

        for (int i = 0; i < totalSlots; i++) {

            String fileName = String.format("%s/%s_save_%d.txt", SAVE_DIR, user.getUsername(), i);
            File file = new File(fileName);

            if (file.exists()) {
                summaries[i] = "存档 " + (i + 1) + " (已存在)";
            } else {
                summaries[i] = "【空】";
            }
        }
        return summaries;
    }
}