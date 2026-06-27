package edu.sustech.xiangqi.ai;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class PikafishEngine {
    private static Process process;
    private static BufferedReader reader;
    private static BufferedWriter writer;

    private static synchronized boolean initEngine() {
        if (process != null && process.isAlive()) {
            return true;
        }

        try {
            File engineFile = new File("bin/pikafish.exe");
            if (!engineFile.exists()) {
                engineFile = new File("d:/vscode/xiangqi5/bin/pikafish.exe");
            }
            if (!engineFile.exists()) {
                System.err.println("Pikafish 引擎文件未找到！请确认 bin/pikafish.exe 存在。");
                return false;
            }

            ProcessBuilder pb = new ProcessBuilder(engineFile.getAbsolutePath());
            pb.directory(engineFile.getParentFile());
            process = pb.start();

            reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
            writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));

            // 发送初始化指令
            sendCommand("uci");
            sendCommand("isready");

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equals("readyok")) {
                    break;
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static void sendCommand(String cmd) throws Exception {
        if (writer != null) {
            writer.write(cmd + "\n");
            writer.flush();
        }
    }

    public static synchronized String getBestMove(String fen, int moveTimeMs) {
        if (!initEngine()) {
            return null;
        }

        try {
            sendCommand("position fen " + fen);
            sendCommand("go movetime " + moveTimeMs);

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("bestmove")) {
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 2) {
                        return parts[1];
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            closeEngine();
        }
        return null;
    }

    public static synchronized void closeEngine() {
        try {
            if (writer != null) {
                sendCommand("quit");
            }
        } catch (Exception ignored) {}
        if (process != null) {
            process.destroy();
            process = null;
        }
    }
}
