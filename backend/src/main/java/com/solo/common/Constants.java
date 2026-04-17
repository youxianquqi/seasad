package com.solo.common;

public class Constants {
    // User roles
    public static final String ROLE_STUDENT = "student";
    public static final String ROLE_ORGANIZATION = "organization";
    public static final String ROLE_ADMIN = "admin";

    // Club certification status
    public static final String CERT_STATUS_PENDING = "pending";
    public static final String CERT_STATUS_APPROVED = "approved";
    public static final String CERT_STATUS_REJECTED = "rejected";

    // Article audit status
    public static final String AUDIT_STATUS_DRAFT = "draft";
    public static final String AUDIT_STATUS_PENDING = "pending";
    public static final String AUDIT_STATUS_APPROVED = "approved";
    public static final String AUDIT_STATUS_REJECTED = "rejected";

    // Visibility
    public static final String VISIBILITY_PUBLIC = "public";
    public static final String VISIBILITY_MEMBERS_ONLY = "members_only";
    public static final String VISIBILITY_PRIVATE = "private";

    // Recruitment types
    public static final String RECRUITMENT_TYPE_INTERNSHIP = "internship";
    public static final String RECRUITMENT_TYPE_RECRUITMENT = "recruitment";
    public static final String RECRUITMENT_TYPE_TASK = "task";
    public static final String RECRUITMENT_TYPE_COOPERATION = "cooperation";

    // User status
    public static final String USER_STATUS_ACTIVE = "active";
    public static final String USER_STATUS_BANNED = "banned";

    // Activity status
    public static final String ACTIVITY_STATUS_PUBLISHED = "published";

    // Activity registration status
    public static final String ACTIVITY_REGISTRATION_REGISTERED = "registered";
    public static final String ACTIVITY_REGISTRATION_CANCELLED = "cancelled";

    // Recruitment status
    public static final String RECRUITMENT_STATUS_PUBLISHED = "published";
    public static final String RECRUITMENT_STATUS_OPEN = "open";
    public static final String RECRUITMENT_STATUS_CLOSED = "closed";
    public static final String RECRUITMENT_STATUS_DRAFT = "draft";

    // Recruitment application status
    public static final String RECRUITMENT_APPLICATION_SUBMITTED = "submitted";
    public static final String RECRUITMENT_APPLICATION_PENDING = "pending";
    public static final String RECRUITMENT_APPLICATION_ACCEPTED = "accepted";
    public static final String RECRUITMENT_APPLICATION_REJECTED = "rejected";
    public static final String RECRUITMENT_APPLICATION_WITHDRAWN = "withdrawn";

    // Club member role
    public static final String CLUB_ROLE_OWNER = "owner";
    public static final String CLUB_ROLE_ADMIN = "admin";
    public static final String CLUB_ROLE_MEMBER = "member";

    // Report target types
    public static final String REPORT_TARGET_TYPE_USER = "user";
    public static final String REPORT_TARGET_TYPE_CLUB = "club";
    public static final String REPORT_TARGET_TYPE_ARTICLE = "article";
    public static final String REPORT_TARGET_TYPE_RECRUITMENT = "recruitment";
    public static final String REPORT_TARGET_TYPE_MESSAGE = "message";

    // Report reason types
    public static final String REPORT_REASON_TYPE_SPAM = "spam";
    public static final String REPORT_REASON_TYPE_ILLEGAL = "illegal";
    public static final String REPORT_REASON_TYPE_ABUSE = "abuse";
    public static final String REPORT_REASON_TYPE_MISLEADING = "misleading";
    public static final String REPORT_REASON_TYPE_OTHER = "other";

    // Report process status
    public static final String REPORT_PROCESS_STATUS_PENDING = "pending";
    public static final String REPORT_PROCESS_STATUS_PROCESSED = "processed";

    // Report actions
    public static final String REPORT_ACTION_APPROVE = "approve";
    public static final String REPORT_ACTION_REJECT = "reject";
    public static final String REPORT_ACTION_BAN = "ban";
    public static final String REPORT_ACTION_REMOVE = "remove";
}
