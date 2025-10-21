<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>File Manager</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }
        .container { max-width: 1200px; margin: 0 auto; background: white; padding: 20px; border-radius: 5px; }
        .header {
            background: #2c3e50;
            color: white;
            padding: 10px;
            border-radius: 3px;
            margin-bottom: 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .header h1, .header p { margin: 0; }

        .user-controls { display: flex; align-items: center; }
        .user-info { margin-right: 15px; font-size: 0.9em; }
        .logout-btn {
            background-color: #e74c3c;
            color: white;
            border: none;
            padding: 8px 15px;
            text-align: center;
            text-decoration: none;
            display: inline-block;
            font-size: 14px;
            border-radius: 3px;
            cursor: pointer;
        }

        .breadcrumb { background: #ecf0f1; padding: 10px; border-radius: 3px; margin-bottom: 20px; }
        .file-table { width: 100%; border-collapse: collapse; }
        .file-table th, .file-table td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        .file-table th { background-color: #34495e; color: white; }
        .file-table tr:nth-child(even) { background-color: #f2f2f2; }
        .file-table tr:hover { background-color: #ddd; }
        .directory-link, .file-link, .nav-link { color: #2980b9; text-decoration: none; }
        .directory-link:hover, .file-link:hover, .nav-link:hover { text-decoration: underline; }
        .error { color: #e74c3c; background: #ffeaea; padding: 10px; border-radius: 3px; margin-bottom: 20px; }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <div>
                <h1>Менеджер Файлов</h1>
                <p style="font-size: 0.8em; margin: 0;">Текущий путь: <span style="font-family: monospace;">${currentPath}</span></p>
            </div>

            <div class="user-controls">
                <span class="user-info">Пользователь: **${username}**</span>

                <form action="${pageContext.request.contextPath}/logout" method="post" style="margin: 0;">
                    <button type="submit" class="logout-btn">Выход</button>
                </form>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="error">
                <strong>Ошибка:</strong> ${error}
            </div>
        </c:if>

        <div class="breadcrumb">
            <c:if test="${not empty parentPath}">
                <a href="files?path=${parentPath}" class="nav-link">На уровень выше</a> |
            </c:if>
            <a href="files" class="nav-link">Домашняя директория</a>
        </div>

        <table class="file-table">
            <thead>
                <tr>
                    <th>Имя</th>
                    <th style="width: 150px;">Размер</th>
                    <th style="width: 180px;">Дата изменения</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${fileItems}">
                    <tr>
                        <td>
                            <c:choose>
                                <c:when test="${item.directory}">
                                    <a href="files?path=${item.encodedPath}" class="directory-link">📁 ${item.name}</a>
                                </c:when>
                                <c:otherwise>
                                    <a href="download?file=${item.encodedPath}" class="file-link">📄 ${item.name}</a>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>${item.formattedSize}</td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <c:if test="${empty fileItems}">
            <p style="text-align: center; color: #7f8c8d; margin-top: 20px;">
                Директория пуста
            </p>
        </c:if>
    </div>
</body>
</html>