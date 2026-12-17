package com.africalink.social.service;

import com.africalink.social.dto.GroupeView;

import java.util.List;
import java.util.Optional;

/**
 * Contrat d'accès aux données des groupes, découplant {@link GroupeService} d'Hibernate.
 */
public interface GroupeRepository {

    record GroupeAccessInfo(Integer idGroupe, String visibilite, Integer createurId) {
    }

    List<GroupeView> findVisibleGroups(Integer currentUserId);

    List<GroupeView> findUserGroups(Integer userId);

    Optional<GroupeAccessInfo> findGroupAccessInfo(Integer groupId);

    Optional<String> findMemberRole(Integer groupId, Integer userId);

    void createGroup(Integer creatorId, String nom, String description, String visibilite);

    void addMember(Integer groupId, Integer userId, String role);

    void removeMember(Integer groupId, Integer userId);
}
