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
 * Sert les photos de profil enregistrées dans le dossier local persistant.
 */
@WebServlet(name = "AvatarServlet", urlPatterns = {"/media/avatars/*"})
public class AvatarServlet extends HttpServlet {

    public static final Path AVATAR_DIR = Paths.get(
            System.getProperty("user.home"), "africalink-uploads", "avatars");

    private static final Pattern SAFE_FILENAME =
            Pattern.compile("^[a-zA-Z0-9._-]+\\.(jpg|jpeg|png|webp|gif)$");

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

        Path file = AVATAR_DIR.resolve(filename).normalize();
        if (!file.startsWith(AVATAR_DIR) || !Files.isRegularFile(file)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType = Files.probeContentType(file);
        if (contentType == null) {
            contentType = "image/jpeg";
        }
        response.setContentType(contentType);
        response.setContentLengthLong(Files.size(file));
        response.setHeader("Cache-Control", "public, max-age=3600");
        Files.copy(file, response.getOutputStream());
    }
}
