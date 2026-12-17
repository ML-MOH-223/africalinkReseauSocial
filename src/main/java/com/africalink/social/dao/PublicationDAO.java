package com.africalink.social.dao;

import com.africalink.social.model.Abonnement;
import com.africalink.social.model.AbonnementId;
import com.africalink.social.model.Commentaire;
import com.africalink.social.model.Fichier;
import com.africalink.social.model.MediaPublication;
import com.africalink.social.model.ProfilSocial;
import com.africalink.social.model.Publication;
import com.africalink.social.model.Reaction;
import com.africalink.social.model.Signalement;
import com.africalink.social.model.Utilisateur;
import com.africalink.social.service.MediaAccessRepository;
import com.africalink.social.util.DateFormatUtil;
import com.africalink.social.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * DAO complet pour les publications, réactions, commentaires et signalements.
 */
public class PublicationDAO implements MediaAccessRepository {

    public static class CommentView {
        private final String auteurNom;
        private final String auteurInitiales;
        private final String contenu;

        public CommentView(String auteurNom, String auteurInitiales, String contenu) {
            this.auteurNom = auteurNom;
            this.auteurInitiales = auteurInitiales;
            this.contenu = contenu;
        }

        public String getAuteurNom() {
            return auteurNom;
        }

        public String getAuteurInitiales() {
            return auteurInitiales;
        }

        public String getContenu() {
            return contenu;
        }
    }

    public static class MediaView {
        private final String url;
        private final String nomFichier;
        private final String typeMime;

        public MediaView(String url, String nomFichier, String typeMime) {
            this.url = url;
            this.nomFichier = nomFichier;
            this.typeMime = typeMime == null ? "" : typeMime.toLowerCase();
        }

        public String getUrl() {
            return url;
        }

        public String getNomFichier() {
            return nomFichier;
        }

        public String getTypeMime() {
            return typeMime;
        }

        public boolean isImage() {
            return typeMime.startsWith("image/");
        }

        public boolean isVideo() {
            return typeMime.startsWith("video/");
        }
    }

    public static class PublicationView {
        private final Integer idPublication;
        private final Integer auteurId;
        private final String auteurNom;
        private final String auteurInitiales;
        private final String auteurPhotoUrl;
        private final String auteurHandle;
        private final String auteurPays;
        private final String contenu;
        private final String visibilite;
        private final String dateRelative;
        private final long reactionsCount;
        private final boolean likedByMe;
        private final List<CommentView> commentaires;
        private final List<MediaView> medias;

        public PublicationView(Integer idPublication, Integer auteurId, String auteurNom,
                               String auteurInitiales, String auteurPhotoUrl, String auteurHandle, String auteurPays,
                               String contenu, String visibilite, String dateRelative,
                               long reactionsCount, boolean likedByMe,
                               List<CommentView> commentaires, List<MediaView> medias) {
            this.idPublication = idPublication;
            this.auteurId = auteurId;
            this.auteurNom = auteurNom;
            this.auteurInitiales = auteurInitiales;
            this.auteurPhotoUrl = auteurPhotoUrl;
            this.auteurHandle = auteurHandle;
            this.auteurPays = auteurPays;
            this.contenu = contenu;
            this.visibilite = visibilite;
            this.dateRelative = dateRelative;
            this.reactionsCount = reactionsCount;
            this.likedByMe = likedByMe;
            this.commentaires = commentaires;
            this.medias = medias;
        }

        public Integer getIdPublication() {
            return idPublication;
        }

        public Integer getAuteurId() {
            return auteurId;
        }

        public String getAuteurNom() {
            return auteurNom;
        }

        public String getAuteurInitiales() {
            return auteurInitiales;
        }

        public String getAuteurPhotoUrl() {
            return auteurPhotoUrl;
        }

        public String getAuteurHandle() {
            return auteurHandle;
        }

        public String getAuteurPays() {
            return auteurPays;
        }

        public String getContenu() {
            return contenu;
        }

        public String getVisibilite() {
            return visibilite;
        }

        public String getDateRelative() {
            return dateRelative;
        }

        public long getReactionsCount() {
            return reactionsCount;
        }

        public boolean isLikedByMe() {
            return likedByMe;
        }

        public List<CommentView> getCommentaires() {
            return commentaires;
        }

        public int getCommentairesCount() {
            return commentaires.size();
        }

        public List<MediaView> getMedias() {
            return medias;
        }
    }

    public List<PublicationView> findFeedPublications(Integer currentUserId, String searchQuery) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Publication> pubs = session.createQuery(
                            "FROM Publication p WHERE p.visibilite = 'public' OR p.auteur.idUtilisateur = :uid "
                                    + "OR (p.visibilite = 'abonnes' AND p.auteur.idUtilisateur IN "
                                    + "(SELECT a.id.idAbonnement FROM Abonnement a WHERE a.id.idAbonne = :uid)) "
                                    + "ORDER BY p.datePublication DESC, p.idPublication DESC",
                            Publication.class)
                    .setParameter("uid", currentUserId)
                    .setMaxResults(50)
                    .list();

            List<PublicationView> views = toViews(session, pubs, currentUserId);
            if (searchQuery == null || searchQuery.trim().isEmpty()) {
                return views;
            }
            String q = searchQuery.trim().toLowerCase();
            List<PublicationView> filtered = new ArrayList<>();
            for (PublicationView v : views) {
                String hay = (v.getAuteurNom() + " " + v.getAuteurHandle() + " "
                        + v.getAuteurPays() + " " + v.getContenu()).toLowerCase();
                if (hay.contains(q)) {
                    filtered.add(v);
                }
            }
            return filtered;
        }
    }

    public List<PublicationView> findByAuthor(Integer authorId, Integer currentUserId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Publication> pubs = session.createQuery(
                            "FROM Publication p WHERE p.auteur.idUtilisateur = :authorId "
                                    + "ORDER BY p.datePublication DESC, p.idPublication DESC",
                            Publication.class)
                    .setParameter("authorId", authorId)
                    .setMaxResults(30)
                    .list();
            return toViews(session, pubs, currentUserId);
        }
    }

    public long countByAuthor(Integer authorId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "SELECT COUNT(p.idPublication) FROM Publication p WHERE p.auteur.idUtilisateur = :authorId",
                            Long.class)
                    .setParameter("authorId", authorId)
                    .uniqueResult();
            return count == null ? 0L : count;
        }
    }

    public void createPublication(Integer authorId, String contenu, String visibilite) {
        createPublicationWithMedia(authorId, contenu, visibilite, null, null, null, null);
    }

    public void createPublicationWithMedia(Integer authorId, String contenu, String visibilite,
                                           String nomFichier, String urlStockage,
                                           String typeMime, Long tailleOctets) {
        String cleanVis = "public";
        if ("abonnes".equals(visibilite) || "prive".equals(visibilite)) {
            cleanVis = visibilite;
        }
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Utilisateur auteur = session.getReference(Utilisateur.class, authorId);
            Publication pub = new Publication();
            pub.setAuteur(auteur);
            pub.setContenu(contenu == null ? "" : contenu.trim());
            pub.setVisibilite(cleanVis);
            session.persist(pub);

            if (urlStockage != null && !urlStockage.isBlank()) {
                Fichier fichier = new Fichier();
                fichier.setUtilisateur(auteur);
                fichier.setNomFichier(nomFichier != null ? nomFichier : "fichier");
                fichier.setUrlStockage(urlStockage);
                fichier.setTypeMime(typeMime);
                fichier.setTailleOctets(tailleOctets);
                session.persist(fichier);

                MediaPublication media = new MediaPublication();
                media.setPublication(pub);
                media.setFichier(fichier);
                media.setOrdreAffichage((short) 0);
                session.persist(media);
            }

            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public void toggleReaction(Integer publicationId, Integer userId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Reaction existing = session.createQuery(
                            "FROM Reaction r WHERE r.publication.idPublication = :pid AND r.utilisateur.idUtilisateur = :uid",
                            Reaction.class)
                    .setParameter("pid", publicationId)
                    .setParameter("uid", userId)
                    .uniqueResult();
            if (existing != null) {
                session.remove(existing);
            } else {
                Reaction r = new Reaction();
                r.setPublication(session.getReference(Publication.class, publicationId));
                r.setUtilisateur(session.getReference(Utilisateur.class, userId));
                r.setTypeReaction("jaime");
                session.persist(r);
            }
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public void addComment(Integer publicationId, Integer authorId, String contenu) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Commentaire c = new Commentaire();
            c.setPublication(session.getReference(Publication.class, publicationId));
            c.setAuteur(session.getReference(Utilisateur.class, authorId));
            c.setContenu(contenu.trim());
            session.persist(c);
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public void reportPublication(Integer publicationId, Integer userId, String motif) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Signalement sig = new Signalement();
            sig.setUtilisateur(session.getReference(Utilisateur.class, userId));
            sig.setTypeContenu("publication");
            sig.setIdContenu(publicationId);
            sig.setMotif(motif == null || motif.isBlank() ? "Contenu inapproprié" : motif.trim());
            sig.setStatut("nouveau");
            session.persist(sig);
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public boolean updatePublication(Integer publicationId, Integer authorId,
                                     String newContenu, String newVisibilite) {
        String cleanVis = "public";
        if ("abonnes".equals(newVisibilite) || "prive".equals(newVisibilite)) {
            cleanVis = newVisibilite;
        }
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Publication pub = session.get(Publication.class, publicationId);
            if (pub == null || !pub.getAuteur().getIdUtilisateur().equals(authorId)) {
                tx.rollback();
                return false;
            }
            pub.setContenu(newContenu.trim());
            pub.setVisibilite(cleanVis);
            session.merge(pub);
            tx.commit();
            return true;
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public boolean deletePublication(Integer publicationId, Integer authorId) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Publication pub = session.get(Publication.class, publicationId);
            if (pub == null || !pub.getAuteur().getIdUtilisateur().equals(authorId)) {
                tx.rollback();
                return false;
            }
            session.remove(pub);
            tx.commit();
            return true;
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    @Override
    public Optional<MediaPublicationAccess> findMediaPublicationAccess(String storedUrl) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Object[] row = session.createQuery(
                            "SELECT mp.publication.auteur.idUtilisateur, mp.publication.visibilite, mp.fichier.nomFichier "
                                    + "FROM MediaPublication mp "
                                    + "WHERE mp.fichier.urlStockage = :url",
                            Object[].class)
                    .setParameter("url", storedUrl)
                    .setMaxResults(1)
                    .uniqueResult();
            if (row == null) {
                return Optional.empty();
            }
            return Optional.of(new MediaPublicationAccess(
                    (Integer) row[0],
                    (String) row[1],
                    (String) row[2]));
        }
    }

    @Override
    public boolean isFollower(Integer followerId, Integer authorId) {
        if (followerId == null || authorId == null) {
            return false;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Abonnement.class, new AbonnementId(followerId, authorId)) != null;
        }
    }

    private List<PublicationView> toViews(Session session, List<Publication> pubs, Integer currentUserId) {
        if (pubs.isEmpty()) {
            return List.of();
        }

        List<Integer> pubIds = new ArrayList<>();
        Set<Integer> authorIds = new HashSet<>();
        for (Publication p : pubs) {
            pubIds.add(p.getIdPublication());
            authorIds.add(p.getAuteur().getIdUtilisateur());
        }

        Map<Integer, String> handlesByUserId = new HashMap<>();
        Map<Integer, String> photosByUserId = new HashMap<>();
        List<ProfilSocial> profils = session.createQuery(
                        "FROM ProfilSocial ps WHERE ps.utilisateur.idUtilisateur IN (:uids)",
                        ProfilSocial.class)
                .setParameterList("uids", authorIds)
                .list();
        for (ProfilSocial ps : profils) {
            Integer uid = ps.getUtilisateur().getIdUtilisateur();
            String pseudo = ps.getPseudo();
            handlesByUserId.put(uid, pseudo.startsWith("@") ? pseudo : "@" + pseudo);
            if (ps.getPhotoProfil() != null && !ps.getPhotoProfil().isBlank()) {
                photosByUserId.put(uid, ps.getPhotoProfil());
            }
        }

        Map<Integer, Long> reactionCounts = new HashMap<>();
        List<Object[]> countRows = session.createQuery(
                        "SELECT r.publication.idPublication, COUNT(r.idReaction) FROM Reaction r "
                                + "WHERE r.publication.idPublication IN (:pids) GROUP BY r.publication.idPublication",
                        Object[].class)
                .setParameterList("pids", pubIds)
                .list();
        for (Object[] row : countRows) {
            reactionCounts.put((Integer) row[0], (Long) row[1]);
        }

        Set<Integer> likedByMe = new HashSet<>(session.createQuery(
                        "SELECT r.publication.idPublication FROM Reaction r "
                                + "WHERE r.publication.idPublication IN (:pids) AND r.utilisateur.idUtilisateur = :uid",
                        Integer.class)
                .setParameterList("pids", pubIds)
                .setParameter("uid", currentUserId)
                .list());

        Map<Integer, List<CommentView>> commentsByPubId = new HashMap<>();
        List<Commentaire> allComments = session.createQuery(
                        "FROM Commentaire c WHERE c.publication.idPublication IN (:pids) ORDER BY c.dateCreation ASC",
                        Commentaire.class)
                .setParameterList("pids", pubIds)
                .list();
        for (Commentaire c : allComments) {
            Integer pid = c.getPublication().getIdPublication();
            commentsByPubId.computeIfAbsent(pid, k -> new ArrayList<>())
                    .add(new CommentView(
                            c.getAuteur().getNomComplet(),
                            c.getAuteur().getInitiales(),
                            c.getContenu()));
        }

        Map<Integer, List<MediaView>> mediasByPubId = new HashMap<>();
        List<MediaPublication> allMedias = session.createQuery(
                        "FROM MediaPublication mp WHERE mp.publication.idPublication IN (:pids) "
                                + "ORDER BY mp.ordreAffichage ASC, mp.idMedia ASC",
                        MediaPublication.class)
                .setParameterList("pids", pubIds)
                .list();
        for (MediaPublication mp : allMedias) {
            Integer pid = mp.getPublication().getIdPublication();
            Fichier f = mp.getFichier();
            mediasByPubId.computeIfAbsent(pid, k -> new ArrayList<>())
                    .add(new MediaView(f.getUrlStockage(), f.getNomFichier(), f.getTypeMime()));
        }

        List<PublicationView> result = new ArrayList<>();
        for (Publication p : pubs) {
            Utilisateur a = p.getAuteur();
            String handle = handlesByUserId.getOrDefault(
                    a.getIdUtilisateur(),
                    "@" + a.getPrenom().toLowerCase().replaceAll("[^a-z0-9]", ""));
            String pays = a.getPays() != null && !a.getPays().isBlank() ? a.getPays() : "Afrique";
            result.add(new PublicationView(
                    p.getIdPublication(),
                    a.getIdUtilisateur(),
                    a.getNomComplet(),
                    a.getInitiales(),
                    photosByUserId.get(a.getIdUtilisateur()),
                    handle,
                    pays,
                    p.getContenu(),
                    p.getVisibilite(),
                    DateFormatUtil.formatRelative(p.getDatePublication()),
                    reactionCounts.getOrDefault(p.getIdPublication(), 0L),
                    likedByMe.contains(p.getIdPublication()),
                    commentsByPubId.getOrDefault(p.getIdPublication(), List.of()),
                    mediasByPubId.getOrDefault(p.getIdPublication(), List.of())));
        }
        return result;
    }
}
