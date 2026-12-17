package com.africalink.social.service;

import com.africalink.social.dto.SuggestionView;
import com.africalink.social.model.ProfilSocial;
import com.africalink.social.model.Utilisateur;

import java.util.List;

/**
 * Contrat d'accès aux données du profil social et des abonnements,
 * découplant {@link ProfilService} d'Hibernate.
 */
public interface SocialRepository {

    ProfilSocial findOrCreateProfil(Utilisateur utilisateur);

    boolean isPseudoTakenByOther(String pseudo, Integer currentUserId);

    Utilisateur updateProfil(Integer userId, String prenom, String nom,
                             String pseudo, String pays, String biographie);

    ProfilSocial updatePhotoProfil(Integer userId, String photoUrl);

    long countFollowers(Integer userId);

    long countFollowing(Integer userId);

    boolean isFollowing(Integer followerId, Integer targetId);

    boolean isActiveUser(Integer userId);

    void addFollow(Integer followerId, Integer targetId);

    void removeFollow(Integer followerId, Integer targetId);

    List<SuggestionView> findSuggestions(Integer currentUserId, int limit);
}
