package edu.sustech.xiangqi.controller;

import edu.sustech.xiangqi.model.User;

import java.io.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

public class UserManager {

    private static final Map<String, User> users = new HashMap<>();

    private static final String DATA_FILE = "users.txt";

    // 静态代码块，自动读取
    static {
        loadUsers();
    }

    //SHA-256加密
    private static String encrypt(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("加密算法不存在", e);
        }
    }


    private static void loadUsers() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {

                String[] parts = line.split(":");
                if (parts.length >= 2) {
                    User user = new User(parts[0], parts[1]);
                    if (parts.length > 2) {
                        try {
                            user.setScore(Integer.parseInt(parts[2]));
                        } catch (NumberFormatException e) {

                        }
                    }
                    users.put(parts[0], user);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public static void saveUsers() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (User user : users.values()) {
                writer.write(user.getUsername() + ":" + user.getPassword() + ":" + user.getScore());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public static int register(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return 2;
        }
        if (users.containsKey(username)) {
            return 1;
        }

        // 加密密码后存储
        String encryptedPassword = encrypt(password);
        User newUser = new User(username, encryptedPassword);

        users.put(username, newUser);
        saveUsers();
        return 0;
    }


    public static User login(String username, String password) {
        User user = users.get(username);
        if (user != null) {

            if (user.getPassword().equals(encrypt(password))) {
                return user;
            }
        }
        return null;
    }
}