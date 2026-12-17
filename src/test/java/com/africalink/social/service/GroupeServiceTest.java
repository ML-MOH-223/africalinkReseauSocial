package com.africalink.social.service;

import com.africalink.social.dao.GroupeDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GroupeServiceTest {

    private StubGroupeRepository repository;
    private GroupeService service;

    @BeforeEach
    void setUp() {
        repository = new StubGroupeRepository();
        service = new GroupeService(repository);
    }

    @Test
    void createGroupRejectsBlankName() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.createGroup(1, "   ", "Description", "public"));
        assertEquals(GroupeService.ERROR_GROUP_NAME_REQUIRED, ex.getMessage());
        assertEquals(0, repository.createCalls);
    }

    @Test
    void createGroupNormalizesInputsAndVisibility() throws BusinessException {
        String nom = service.createGroup(10, "  Tech Afrique  ", "  Entraide dev  ", "invalide");
        assertEquals("Tech Afrique", nom);
        assertEquals(1, repository.createCalls);
        assertEquals("public", repository.lastCreatedVisibility);

        service.createGroup(10, "Club Privé", "   ", "prive");
        assertEquals(2, repository.createCalls);
        assertEquals("prive", repository.lastCreatedVisibility);
    }

    @Test
    void nonMemberCanJoinPublicGroup() throws BusinessException {
        repository.groups.put(1, new GroupeRepository.GroupeAccessInfo(1, "public", 99));

        service.toggleMembership(1, 5);

        assertEquals(1, repository.addMemberCalls);
        assertEquals("membre", repository.lastAddedRole);
        assertEquals(0, repository.removeMemberCalls);
    }

    @Test
    void nonMemberCannotJoinPrivateGroupAndGetsSameErrorAsMissingGroup() {
        repository.groups.put(2, new GroupeRepository.GroupeAccessInfo(2, "prive", 99));

        BusinessException privateEx = assertThrows(BusinessException.class, () ->
                service.toggleMembership(2, 5));
        BusinessException missingEx = assertThrows(BusinessException.class, () ->
                service.toggleMembership(999, 5));

        assertEquals(GroupeService.ERROR_GROUP_UNAVAILABLE, privateEx.getMessage());
        assertEquals(privateEx.getMessage(), missingEx.getMessage());
        assertEquals(0, repository.addMemberCalls);
        assertEquals(0, repository.removeMemberCalls);
    }

    @Test
    void creatorCannotLeaveOwnGroup() {
        repository.groups.put(3, new GroupeRepository.GroupeAccessInfo(3, "public", 10));
        repository.setRole(3, 10, "membre");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.toggleMembership(3, 10));

        assertEquals(GroupeService.ERROR_ADMIN_CANNOT_LEAVE, ex.getMessage());
        assertEquals(0, repository.removeMemberCalls);
    }

    @Test
    void administratorCannotLeaveGroup() {
        repository.groups.put(4, new GroupeRepository.GroupeAccessInfo(4, "prive", 99));
        repository.setRole(4, 20, "administrateur");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.toggleMembership(4, 20));

        assertEquals(GroupeService.ERROR_ADMIN_CANNOT_LEAVE, ex.getMessage());
        assertEquals(0, repository.removeMemberCalls);
    }

    @Test
    void regularMemberCanLeavePublicOrPrivateGroup() throws BusinessException {
        repository.groups.put(5, new GroupeRepository.GroupeAccessInfo(5, "prive", 99));
        repository.setRole(5, 30, "membre");

        service.toggleMembership(5, 30);

        assertEquals(1, repository.removeMemberCalls);
        assertEquals(0, repository.addMemberCalls);
    }

    @Test
    void nullGroupIdReturnsUnavailableError() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.toggleMembership(null, 5));
        assertEquals(GroupeService.ERROR_GROUP_UNAVAILABLE, ex.getMessage());
    }

    private static class StubGroupeRepository implements GroupeRepository {
        final Map<Integer, GroupeAccessInfo> groups = new HashMap<>();
        final Map<String, String> roles = new HashMap<>();

        int createCalls;
        String lastCreatedVisibility;
        int addMemberCalls;
        String lastAddedRole;
        int removeMemberCalls;

        void setRole(Integer groupId, Integer userId, String role) {
            roles.put(groupId + ":" + userId, role);
        }

        @Override
        public List<GroupeDAO.GroupeView> findVisibleGroups(Integer currentUserId) {
            return List.of();
        }

        @Override
        public List<GroupeDAO.GroupeView> findUserGroups(Integer userId) {
            return List.of();
        }

        @Override
        public Optional<GroupeAccessInfo> findGroupAccessInfo(Integer groupId) {
            return Optional.ofNullable(groups.get(groupId));
        }

        @Override
        public Optional<String> findMemberRole(Integer groupId, Integer userId) {
            return Optional.ofNullable(roles.get(groupId + ":" + userId));
        }

        @Override
        public void createGroup(Integer creatorId, String nom, String description, String visibilite) {
            this.createCalls++;
            this.lastCreatedVisibility = visibilite;
        }

        @Override
        public void addMember(Integer groupId, Integer userId, String role) {
            this.addMemberCalls++;
            this.lastAddedRole = role;
        }

        @Override
        public void removeMember(Integer groupId, Integer userId) {
            this.removeMemberCalls++;
        }
    }
}
