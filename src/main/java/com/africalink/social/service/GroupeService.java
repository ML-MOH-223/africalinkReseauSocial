package com.africalink.social.service;

import com.africalink.social.dao.GroupeDAO;
import com.africalink.social.dto.GroupeView;

import java.util.List;
import java.util.Optional;

/**
 * Service métier des groupes : règles de création, visibilité des groupes privés
 * et contrôle serveur des adhésions / départs.
 */
public class GroupeService {

    public static final String ERROR_GROUP_NAME_REQUIRED = "Le nom du groupe est obligatoire.";
    public static final String ERROR_GROUP_UNAVAILABLE = "Groupe introuvable ou inaccessible.";
    public static final String ERROR_ADMIN_CANNOT_LEAVE = "Le créateur et les administrateurs ne peuvent pas quitter le groupe.";

    private final GroupeRepository groupeRepository;

    public GroupeService() {
        this(new GroupeDAO());
    }

    public GroupeService(GroupeRepository groupeRepository) {
        this.groupeRepository = groupeRepository;
    }

    public List<GroupeView> listVisibleGroups(Integer currentUserId) {
        return groupeRepository.findVisibleGroups(currentUserId);
    }

    public List<GroupeView> listUserGroups(Integer userId) {
        return groupeRepository.findUserGroups(userId);
    }

    /**
     * Valide et crée un nouveau groupe.
     *
     * @return le nom nettoyé du groupe créé
     */
    public String createGroup(Integer creatorId, String rawNom, String rawDescription, String rawVisibilite)
            throws BusinessException {
        String nom = rawNom == null ? "" : rawNom.trim();
        if (nom.isEmpty()) {
            throw new BusinessException(ERROR_GROUP_NAME_REQUIRED);
        }
        String description = rawDescription == null || rawDescription.isBlank() ? null : rawDescription.trim();
        String visibilite = "prive".equals(rawVisibilite) ? "prive" : "public";
        groupeRepository.createGroup(creatorId, nom, description, visibilite);
        return nom;
    }

    /**
     * Rejoint ou quitte un groupe en appliquant les contrôles de droits côté serveur :
     * - un groupe inexistant ou privé (pour un non-membre) renvoie exactement le même message ;
     * - le créateur et les administrateurs ne peuvent pas quitter le groupe ;
     * - les membres actuels d'un groupe privé peuvent le quitter mais un non-membre ne peut pas le rejoindre.
     */
    public void toggleMembership(Integer groupId, Integer userId) throws BusinessException {
        if (groupId == null || userId == null) {
            throw new BusinessException(ERROR_GROUP_UNAVAILABLE);
        }

        GroupeRepository.GroupeAccessInfo group = groupeRepository.findGroupAccessInfo(groupId)
                .orElseThrow(() -> new BusinessException(ERROR_GROUP_UNAVAILABLE));

        Optional<String> existingRole = groupeRepository.findMemberRole(groupId, userId);

        if (existingRole.isPresent()) {
            boolean isCreator = userId.equals(group.createurId());
            boolean isAdmin = "administrateur".equalsIgnoreCase(existingRole.get());
            if (isCreator || isAdmin) {
                throw new BusinessException(ERROR_ADMIN_CANNOT_LEAVE);
            }
            groupeRepository.removeMember(groupId, userId);
        } else {
            if ("prive".equalsIgnoreCase(group.visibilite())) {
                throw new BusinessException(ERROR_GROUP_UNAVAILABLE);
            }
            groupeRepository.addMember(groupId, userId, "membre");
        }
    }
}
