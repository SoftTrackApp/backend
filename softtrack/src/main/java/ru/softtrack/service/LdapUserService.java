package ru.softtrack.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.filter.EqualsFilter;
import org.springframework.stereotype.Service;
import ru.softtrack.dto.LdapUserDto;
import ru.softtrack.mapper.LdapUserAttributesMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LdapUserService {

    private final LdapTemplate ldapTemplate;
    private final LdapUserAttributesMapper ldapUserAttributesMapper;

    @Value("${ldap.user.search-bases}")
    private String[] USER_BASES;
    @Value("${user.pattern}")
    private String userPattern;
    @Value("${ldap.invalid-uid}")
    private String invalidUid;
    @Value("${ldap.user.student-base}")
    private String studentBase;

    public boolean authenticate(String uid, String password) {
        if (!isValidUid(uid)) return false;
        String filter = new EqualsFilter("uid", uid).encode();
        for (String searchBase : USER_BASES) {
            try {
                if (ldapTemplate.authenticate(searchBase, filter, password)) {
                    return true;
                }
            } catch (Exception e) {
                log.warn("Failed to authenticate in {}: {}", searchBase, e.getMessage());
            }
        }
        return false;
    }

    public LdapUserDto findUserByUid(String uid) {
        if (!isValidUid(uid)) return null;
        String filter = new EqualsFilter("uid", uid).encode();
        for (String searchBase : USER_BASES) {
            try {
                List<LdapUserDto> users = ldapTemplate.search(
                        searchBase,
                        filter,
                        ldapUserAttributesMapper
                );
                if (!users.isEmpty()) {
                    return users.get(0);
                }
            } catch (Exception e) {
                log.warn("Failed to search in {}: {}", searchBase, e.getMessage());
            }
        }
        return null;
    }

    public List<LdapUserDto> getAllStudents() {
        try {
            List<LdapUserDto> students = ldapTemplate.search(
                    studentBase,
                    "(objectClass=person)",
                    ldapUserAttributesMapper
            );
            if (students == null) {
                return List.of();
            }
            return students.stream()
                    .filter(this::isRealUser)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Failed to fetch students from LDAP", e);
            return List.of();
        }
    }

    public boolean isRealUser(LdapUserDto ldapUser) {
        return ldapUser != null && isValidUid(ldapUser.uid());
    }

    public boolean isValidUid(String uid) {
        if (uid == null) return false;
        return uid.matches(userPattern) && !uid.matches(invalidUid);
    }
}