package com.africalink.social.dao;

import com.africalink.social.dto.CommentView;
import com.africalink.social.dto.MediaView;
import com.africalink.social.dto.PublicationView;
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
import com.africalink.social.service.PublicationRepository;
import com.africalink.social.service.PublicationVisibilityPolicy;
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
public class PublicationDAO implements PublicationRepository {

    @Override
    public List<PublicationView> findFeedPublications(Integer currentUserId, String searchQuery) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Publication> pubs = session.createQuery(
                            "FROM Publication p WHERE " + PublicationVisibilityPolicy.HQL_VISIBLE_PREDICATE
                                    + " ORDER BY p.datePublication DESC, p.idPublication DESC",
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

    @Override
    public void createPublicationWithMedia(Integer authorId, String contenu, String visibilite,
                                           String nomFichier, String urlStockage,
                                           String typeMime, Long tailleOctets) {
        String cleanVis = PublicationVisibilityPolicy.normalize(visibilite);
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

    @Override
    public boolean updatePublication(Integer publicationId, Integer authorId,
                                     String newContenu, String newVisibilite) {
        String cleanVis = PublicationVisibilityPolicy.normalize(newVisibilite);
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
    public Optional<PublicationAccessInfo> findPublicationAccess(Integer publicationId) {
        if (publicationId == null) {
            return Optional.empty();
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Publication pub = session.get(Publication.class, publicationId);
            if (pub == null || pub.getAuteur() == null) {
                return Optional.empty();
            }
            return Optional.of(new PublicationAccessInfo(
                    pub.getIdPublication(),
                    pub.getAuteur().getIdUtilisateur(),
                    pub.getVisibilite()));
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
