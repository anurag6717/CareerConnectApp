package com.careerconnect.enums;
public enum PermissionType {
    VIEW_JOB,
    APPLY_JOB,
    UPLOAD_PROFILE,
    MANAGE_APPLICATIONS,
    POST_JOB,
    MANAGE_USERS,
    EXPORT_DATA,
    BULK_UPLOAD,
    RESET_PASSWORD,
    MANAGE_JOBS,
    VIEW_REPORTS;

    public int getLevel() {
        return switch (this) {
            case VIEW_JOB, RESET_PASSWORD -> 0;
            case APPLY_JOB, UPLOAD_PROFILE -> 1;
            case POST_JOB, MANAGE_APPLICATIONS -> 2;
            case MANAGE_USERS, EXPORT_DATA, BULK_UPLOAD, MANAGE_JOBS, VIEW_REPORTS -> 3;
        };
    }
}
