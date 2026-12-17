package com.africalink.social.servlet;

import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.MediaStorageService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Optional;

/**
 * Sert les fichiers joints aux publications après contrôle d'accès par MediaStorageService.
 * Renvoie 404 si le fichier n'existe pas, n'est lié à aucune publication ou si l'utilisateur
 * n'a pas le droit de voir la publication associée.
 */
@WebServlet(name = "MediaFileServlet", urlPatterns = {"/media/files/*"})
public class MediaFileServlet extends HttpServlet {

    private MediaStorageService mediaStorageService;

    @Override
    public void init() {
        this.mediaStorageService = new MediaStorageService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        Utilisateur currentUser = session == null ? null : (Utilisateur) session.getAttribute("utilisateur");
        if (currentUser == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String pathInfo = request.getPathInfo();
        String filename = (pathInfo != null && pathInfo.length() > 1) ? pathInfo.substring(1) : null;

        Optional<MediaStorageService.StoredFile> storedOpt =
                mediaStorageService.resolveAuthorizedPublicationMedia(filename, currentUser.getIdUtilisateur());
        if (storedOpt.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        MediaStorageService.StoredFile stored = storedOpt.get();
        response.setContentType(stored.contentType());
        response.setContentLengthLong(stored.sizeBytes());
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "private, max-age=3600");
        if (stored.downloadAttachment()) {
            String safeHeaderName = stored.downloadName().replaceAll("[^a-zA-Z0-9._-]", "_");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + safeHeaderName + "\"");
        }
        Files.copy(stored.path(), response.getOutputStream());
    }
}
