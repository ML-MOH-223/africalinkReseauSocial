package com.africalink.social.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

/**
 * Sert les fichiers joints aux publications (images, vidéos, documents PDF/texte).
 */
@WebServlet(name = "MediaFileServlet", urlPatterns = {"/media/files/*"})
public class MediaFileServlet extends HttpServlet {

    public static final Path MEDIA_DIR = Paths.get(
            System.getProperty("user.home"), "africalink-uploads", "media");

    private static final Pattern SAFE_FILENAME =
            Pattern.compile("^[a-zA-Z0-9._-]+\\.(jpg|jpeg|png|webp|gif|mp4|webm|ogg|mov|pdf|doc|docx|txt)$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String filename = pathInfo.substring(1);
        if (!SAFE_FILENAME.matcher(filename).matches()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Path file = MEDIA_DIR.resolve(filename).normalize();
        if (!file.startsWith(MEDIA_DIR) || !Files.isRegularFile(file)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType = Files.probeContentType(file);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }
        response.setContentType(contentType);
        response.setContentLengthLong(Files.size(file));
        response.setHeader("Cache-Control", "public, max-age=3600");
        Files.copy(file, response.getOutputStream());
    }
}
