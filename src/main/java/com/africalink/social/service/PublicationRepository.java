package com.africalink.social.service;

import com.africalink.social.dto.PublicationView;

import java.util.List;
import java.util.Optional;

/**
 * Contrat d'accès aux données des publications, découplant {@link FeedService} d'Hibernate.
 */
public interface PublicationRepository extends MediaAccessRepository {

    record PublicationAccessInfo(Integer idPublication, Integer authorId, String visibility) {
    }

    List<PublicationView> findFeedPublications(Integer currentUserId, String searchQuery);

    List<PublicationView> findByAuthor(Integer authorId, Integer currentUserId);

    long countByAuthor(Integer authorId);

    Optional<PublicationAccessInfo> findPublicationAccess(Integer publicationId);

    void createPublicationWithMedia(Integer authorId, String contenu, String visibilite,
                                    String nomFichier, String urlStockage,
                                    String typeMime, Long tailleOctets);

    void toggleReaction(Integer publicationId, Integer userId);

    void addComment(Integer publicationId, Integer authorId, String contenu);

    void reportPublication(Integer publicationId, Integer userId, String motif);

    boolean updatePublication(Integer publicationId, Integer authorId,
                              String newContenu, String newVisibilite);

    boolean deletePublication(Integer publicationId, Integer authorId);
}
