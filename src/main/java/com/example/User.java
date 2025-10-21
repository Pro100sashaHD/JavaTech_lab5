package com.example;

import java.io.File;
import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String email;

    public static final String HOME_ROOT_DIR = System.getProperty("user.home") + File.separator + "filemanager";

    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getHomeDirPath() {
        // Заменяем невалидные символы на подчеркивание для безопасности пути
        String safeUsername = username.replaceAll("[^a-zA-Z0-9.-]", "_");
        return HOME_ROOT_DIR + File.separator + safeUsername;
    }
    public boolean ensureHomeDirectoryExists() {
        File userHome = new File(getHomeDirPath());
        if (!userHome.exists()) {
            System.out.println("Creating home directory for user: " + getHomeDirPath());
            return userHome.mkdirs();
        }
        return true;
    }

    public boolean checkPassword(String plainPassword) {
        return this.password != null && this.password.equals(plainPassword);
    }
}