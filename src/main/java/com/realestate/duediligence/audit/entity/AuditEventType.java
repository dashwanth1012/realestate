package com.realestate.duediligence.audit.entity;

public enum AuditEventType {
    USER_REGISTERED(AuditEventCategory.BUSINESS),
    EMAIL_VERIFIED(AuditEventCategory.SECURITY),
    EMAIL_VERIFICATION_RESENT(AuditEventCategory.SECURITY),
    USER_LOGIN(AuditEventCategory.SECURITY),
    LOGIN_FAILED(AuditEventCategory.SECURITY),
    TOKEN_REFRESHED(AuditEventCategory.SECURITY),
    LOGOUT(AuditEventCategory.SECURITY),
    PASSWORD_CHANGED(AuditEventCategory.SECURITY),
    PASSWORD_RESET_REQUESTED(AuditEventCategory.SECURITY),
    PASSWORD_RESET_COMPLETED(AuditEventCategory.SECURITY),
    PROFILE_UPDATED(AuditEventCategory.BUSINESS),
    ROLE_CHANGED(AuditEventCategory.BUSINESS),
    ACCOUNT_SUSPENDED(AuditEventCategory.BUSINESS),
    ACCOUNT_ACTIVATED(AuditEventCategory.BUSINESS),
    ACCOUNT_LOCKED(AuditEventCategory.SECURITY),
    ACCOUNT_STATUS_CHANGED(AuditEventCategory.BUSINESS);

    private final AuditEventCategory category;

    AuditEventType(AuditEventCategory category) {
        this.category = category;
    }

    public AuditEventCategory getCategory() {
        return category;
    }
}
