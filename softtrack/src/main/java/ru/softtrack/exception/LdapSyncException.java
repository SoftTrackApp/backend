package ru.softtrack.exception;

public class LdapSyncException extends RuntimeException {
    public LdapSyncException(String message, Throwable cause) {
        super(message, cause);
    }
}