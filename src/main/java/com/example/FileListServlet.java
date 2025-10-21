package com.example;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.RequestDispatcher;
import java.io.*;
import java.net.URLEncoder;
import java.util.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.io.File;

@WebServlet("/files")
public class FileListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            String userHomePath = new File(user.getHomeDirPath()).getCanonicalPath();

            String pathParam = request.getParameter("path");
            String currentPath;

            if (pathParam != null && !pathParam.trim().isEmpty()) {
                currentPath = URLDecoder.decode(pathParam, StandardCharsets.UTF_8.toString());
            } else {
                currentPath = userHomePath;
            }

            File currentDir = new File(currentPath);
            String currentCanonicalPath;
            try {
                currentCanonicalPath = currentDir.getCanonicalPath();
            } catch (IOException e) {
                currentCanonicalPath = userHomePath;
                currentDir = new File(currentCanonicalPath);
            }

            if (!currentCanonicalPath.startsWith(userHomePath)) {
                System.err.println("Security warning: Attempted access outside of home directory: " + currentCanonicalPath);

                currentDir = new File(userHomePath);
                currentCanonicalPath = userHomePath;
                currentPath = userHomePath;
                request.setAttribute("error", "Доступ запрещен. Вы были возвращены в домашнюю директорию.");
            }

            if (!currentDir.exists() || !currentDir.isDirectory() || !currentDir.canRead()) {
                String errorMsg = "";
                if (!currentDir.exists() || !currentDir.isDirectory()) {
                    errorMsg = "Директория не найдена: " + currentPath;
                } else if (!currentDir.canRead()) {
                    errorMsg = "Нет прав доступа к: " + currentPath;
                }

                request.setAttribute("error", errorMsg);

                currentDir = new File(userHomePath);
                currentCanonicalPath = userHomePath;
                currentPath = userHomePath;
            }

            String parentPath = null;
            File parentDir = currentDir.getParentFile();

            if (parentDir != null && !currentCanonicalPath.equals(userHomePath)) {
                String parentCanonicalPath = parentDir.getCanonicalPath();

                if (parentCanonicalPath.startsWith(userHomePath)) {
                    parentPath = URLEncoder.encode(parentDir.getAbsolutePath(), StandardCharsets.UTF_8.toString());
                }
            }

            List<FileItem> fileItems = getFileItems(currentDir);

            request.setAttribute("username", user.getUsername());
            request.setAttribute("currentPath", currentPath);
            request.setAttribute("parentPath", parentPath);
            request.setAttribute("fileItems", fileItems);
            request.setAttribute("generationTime", new Date());

            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/file-list.jsp");
            dispatcher.forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Critical Error: " + e.getMessage());
        }
    }

    private List<FileItem> getFileItems(File directory) {
        List<FileItem> items = new ArrayList<>();
        File[] files = directory.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isHidden()) {
                    continue;
                }

                FileItem item = new FileItem();
                item.setName(file.getName());
                item.setPath(file.getAbsolutePath());
                item.setDirectory(file.isDirectory());
                item.setSize(file.length());
                item.setLastModified(new Date(file.lastModified()));

                items.add(item);
            }
        }

        items.sort((a, b) -> {
            if (a.isDirectory() && !b.isDirectory()) {
                return -1;
            } else if (!a.isDirectory() && b.isDirectory()) {
                return 1;
            } else {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });

        return items;
    }
}