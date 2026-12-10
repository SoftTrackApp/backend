package ru.softtrack.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.softtrack.dto.LdapUserDto;
import ru.softtrack.entity.UserEntity;
import ru.softtrack.exception.LdapSyncException;
import ru.softtrack.mapper.LdapUserAttributesMapper;
import ru.softtrack.repository.GroupRepository;
import ru.softtrack.repository.UserRepository;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LdapSyncService {

    private final LdapTemplate ldapTemplate;
    private final LdapUserAttributesMapper ldapUserAttributesMapper;

    //    @Value("${ldap.group.search-bases}")
//    private String[] GROUP_BASES;
    @Value("${ldap.user.search-bases}")
    private String[] USER_BASES;

    private final UserRepository userRepository;
    private final UserService userService;
    private final LdapUserService ldapUserService;
    private final GroupRepository groupRepository;

    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void syncAll() {
        log.info("Starting LDAP sync...");
        try {
            syncUsers();
            log.info("LDAP sync completed");
        } catch (LdapSyncException e) {
            log.error("LDAP sync aborted, no changes applied: {}", e.getMessage());
        }
        //syncGroups();
    }

    private void syncUsers() {
        log.info("Syncing users from LDAP...");

        List<LdapUserDto> ldapUsers = fetchAllLdapUsers();
        Set<String> ldapUids = ldapUsers.stream()
                .map(LdapUserDto::uid)
                .collect(Collectors.toSet());

        int created = 0;
        int updated = 0;
        int deactivated = 0;

        for (LdapUserDto ldapUser : ldapUsers) {
            UserEntity user = userRepository.findById(ldapUser.uid()).orElse(null);

            if (user == null) {
                userService.createUserFromLdap(ldapUser);
                created++;
            } else {
                if (userService.updateUserFromLdap(user,ldapUser)) {
                    updated++;
                }
                if (!user.isActive()) {
                    user.setActive(true);
                    userRepository.save(user);
                    log.info("User reactivated: {}", user.getId());
                }
            }
        }
        if (ldapUids.isEmpty()) {
            log.warn("LDAP returned no users. Skipping deactivation.");
            return;
        }
        long activeCount = userRepository.countByActiveTrue();
        if (activeCount > 0 && ldapUids.size() < activeCount * 0.5) {
            log.error("LDAP returned only {} users (active in DB: {}). Skipping deactivation.",
                    ldapUids.size(), activeCount);
            return;
        }

        List<UserEntity> missingUsers = userRepository.findByActiveTrueAndIdNotIn(ldapUids);
        for (UserEntity user : missingUsers) {
            user.setActive(false);
            userRepository.save(user);
            deactivated++;
            log.info("User deactivated (not in LDAP): {}", user.getId());
        }

        log.info("Sync done: created={}, updated={}, deactivated={}", created, updated, deactivated);
    }

    private List<LdapUserDto> fetchAllLdapUsers() {
        Map<String, LdapUserDto> uniqueUsers = new HashMap<>();
        int total = 0;

        for (String base : USER_BASES) {
            try {
                List<LdapUserDto> users = ldapTemplate.search(
                        base,
                        "(objectClass=person)",
                        ldapUserAttributesMapper
                );
                total += users.size();
                for (LdapUserDto user : users) {
                    if (ldapUserService.isRealUser(user)) {
                        uniqueUsers.putIfAbsent(user.uid(), user);
                    }
                }
            } catch(Exception e) {
                log.error("LDAP search failed in {}. Aborting sync.", base, e);
                throw new LdapSyncException("LDAP search failed in " + base, e);
            }
        }
        log.info("Total users found: {}, unique: {}",total,uniqueUsers.size());
        return new ArrayList<>(uniqueUsers.values());
    }

//    private void syncGroups() {
//        log.info("Syncing groups from LDAP...");
//
//        List<String> ldapGroupNames = fetchAllLdapGroupNames();
//        List<Group> existingLdapGroups = groupRepository.findBySource(GroupSource.LDAP);
//
//        for (String groupName : ldapGroupNames) {
//            Group group = groupRepository.findByNameAndSource(groupName,GroupSource.LDAP)
//                    .orElseGet(() -> {
//                        Group newGroup = new Group();
//                        newGroup.setSource(GroupSource.LDAP);
//                        newGroup.setName(groupName);
//                        return newGroup;
//                    });
//            groupRepository.save(group);
//        }
//
//        for (Group group : existingLdapGroups) {
//            if (!ldapGroupNames.contains(group.getName())) {
//                log.info("Deleting obsolete LDAP group: {}", group.getName());
//                groupRepository.delete(group);
//            }
//        }
//
//        log.info("Groups sync completed: {} LDAP groups in database", ldapGroupNames.size());
//    }
//
//    private List<String> fetchAllLdapGroupNames() {
//        Set<String> allGroupNames = new HashSet<>();
//        for (String base : GROUP_BASES) {
//            List<String> groups = ldapTemplate.search(
//                    base,
//                    "(objectClass=groupOfNames)",
//                    (Attributes attrs) -> getAttr(attrs, "cn")
//            );
//            allGroupNames.addAll(groups);
//        }
//        return new ArrayList<>(allGroupNames);
//    }
//
//    private String getAttr(Attributes attrs, String key) throws NamingException {
//        Attribute attr = attrs.get(key);
//        return attr != null ? (String) attr.get() : null;
//    }
}