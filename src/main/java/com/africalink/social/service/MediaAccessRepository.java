package com.africalink.social.service;

import java.util.Optional;

/**
 * Contrat d'accès aux métadonnées de visibilité d'un fichier joint à une publication.
 */
public interface MediaAccessRepository {

    record MediaPublicationAccess(Integer authorId, String visibility, String originalFileName) {
    }

    Optional<MediaPublicationAccess> findMediaPublicationAccess(String storedUrl);

    boolean isFollower(Integer followerId, Integer authorId);
}
