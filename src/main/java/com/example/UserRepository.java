package com.example;

import java.io.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {

    private static final Map<String, User> USERS = new ConcurrentHashMap<>();

    static {
        File rootDir = new File(User.HOME_ROOT_DIR);
        if (!rootDir.exists()) {
            rootDir.mkdirs();
        }
    }

    public static User findByUsername(String username) {
        User user = USERS.get(username);
        if (user != null) {
            user.ensureHomeDirectoryExists();
        }
        return USERS.get(username);
    }

    public static boolean save(User user) {
        if (USERS.containsKey(user.getUsername())) {
            return false;
        }
        USERS.put(user.getUsername(), user);
        return true;
    }

}