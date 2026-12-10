package ru.softtrack.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class LdapStartupSync {

    private final LdapSyncService ldapSyncService;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        try {
            ldapSyncService.syncAll();
        } catch (Exception e) {
            log.error("Startup LDAP sync failed", e);
        }
    }
}
