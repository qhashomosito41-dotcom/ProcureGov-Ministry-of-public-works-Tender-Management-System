package com.procuregov.servlet;

import com.procuregov.util.SessionUtil;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DownloadServlet — Serves uploaded files (tender notices and bid documents) to authenticated users.
 * The actual filesystem path is NEVER exposed in URLs; only relative paths stored in the database
 * are accepted, and they are resolved server-side against the configured upload directory.
 *
 * URL: /download?file=notices/somefile.pdf
 *
 * @author Mosito Qhasho (2333952)
 */
public class DownloadServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(DownloadServlet.class.getName());

    /**
     * Resolves the requested file path against the upload directory, validates it,
     * and streams the file to the client with the appropriate Content-Type header.
     *
     * @param request  the HTTP request (file parameter = relative path)
     * @param response the HTTP response
     * @throws javax.servlet.ServletException
     * @throws IOException if streaming fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SessionUtil.isLoggedIn(request, response)) return;

        String relativePath = request.getParameter("file");
        if (relativePath == null || relativePath.contains("..")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid file path.");
            return;
        }

        String uploadDir = getServletContext().getInitParameter("uploadDir");
        File file = Paths.get(uploadDir, relativePath).toFile();

        if (!file.exists() || !file.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found.");
            return;
        }

        String fileName = file.getName();
        String contentType = determineMimeType(fileName);

        response.setContentType(contentType);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        response.setContentLengthLong(file.length());

        try (FileInputStream fis = new FileInputStream(file);
             OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Error streaming file: " + relativePath, e);
        }
    }

    /**
     * Determines the MIME type from the file extension.
     *
     * @param fileName the file name
     * @return the corresponding MIME type string
     */
    private String determineMimeType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".pdf"))  return "application/pdf";
        if (lower.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        if (lower.endsWith(".doc"))  return "application/msword";
        return "application/octet-stream";
    }
}
