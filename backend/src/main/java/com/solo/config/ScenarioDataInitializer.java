package com.solo.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.solo.common.Constants;
import com.solo.entity.*;
import com.solo.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Order(2)
@RequiredArgsConstructor
public class ScenarioDataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final ClubMapper clubMapper;
    private final ClubMemberMapper clubMemberMapper;
    private final ClubCertificationRecordMapper clubCertificationRecordMapper;
    private final ActivityMapper activityMapper;
    private final ActivityRegistrationMapper activityRegistrationMapper;
    private final RecruitmentMapper recruitmentMapper;
    private final RecruitmentApplicationMapper recruitmentApplicationMapper;
    private final KnowledgeArticleMapper knowledgeArticleMapper;
    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;
    private final NotificationMapper notificationMapper;
    private final ReportRecordMapper reportRecordMapper;
    private final RankingSnapshotMapper rankingSnapshotMapper;
    private final TagMapper tagMapper;
    private final TagRelationMapper tagRelationMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);

        User admin = ensureUser("admin.qa@solo.local", "admin123456", "QA Admin", Constants.ROLE_ADMIN, null, null, Constants.USER_STATUS_ACTIVE, now.minusDays(60));
        User studentOwner = ensureUser("student.owner@solo.local", "12345678", "Student Owner", Constants.ROLE_STUDENT, "Nexus University", null, Constants.USER_STATUS_ACTIVE, now.minusDays(50));
        User studentAdmin = ensureUser("student.admin@solo.local", "12345678", "Student Admin", Constants.ROLE_STUDENT, "Nexus University", null, Constants.USER_STATUS_ACTIVE, now.minusDays(40));
        User studentMember = ensureUser("student.member@solo.local", "12345678", "Student Member", Constants.ROLE_STUDENT, "Nexus University", null, Constants.USER_STATUS_ACTIVE, now.minusDays(35));
        User studentBanned = ensureUser("student.banned@solo.local", "12345678", "Student Banned", Constants.ROLE_STUDENT, "Nexus University", null, Constants.USER_STATUS_BANNED, now.minusDays(30));
        User orgEnterprise = ensureUser("org.enterprise@solo.local", "12345678", "Bluewave Tech", Constants.ROLE_ORGANIZATION, null, "enterprise", Constants.USER_STATUS_ACTIVE, now.minusDays(45));
        User orgGovernment = ensureUser("org.government@solo.local", "12345678", "City Youth Office", Constants.ROLE_ORGANIZATION, null, "government", Constants.USER_STATUS_ACTIVE, now.minusDays(32));
        User orgFoundation = ensureUser("org.foundation@solo.local", "12345678", "Future Foundation", Constants.ROLE_ORGANIZATION, null, "ngo", Constants.USER_STATUS_ACTIVE, now.minusDays(28));

        Club approvedClub = ensureClub("Nexus AI Club", "Nexus University", "Build practical campus AI products and hold weekly sharing sessions.", studentOwner.getId(), Constants.CERT_STATUS_APPROVED, 96, Constants.VISIBILITY_PUBLIC, now.minusDays(30));
        Club pendingClub = ensureClub("Community Service Club", "Nexus University", "Organize volunteer projects and local community outreach.", studentMember.getId(), Constants.CERT_STATUS_PENDING, 58, Constants.VISIBILITY_PUBLIC, now.minusDays(18));
        Club rejectedClub = ensureClub("Campus Market Lab", "Nexus University", "Student market research and social practice group.", studentAdmin.getId(), Constants.CERT_STATUS_REJECTED, 42, Constants.VISIBILITY_PRIVATE, now.minusDays(14));

        ensureClubMember(approvedClub.getId(), studentOwner.getId(), Constants.CLUB_ROLE_OWNER, now.minusDays(30));
        ensureClubMember(approvedClub.getId(), studentAdmin.getId(), Constants.CLUB_ROLE_ADMIN, now.minusDays(26));
        ensureClubMember(approvedClub.getId(), studentMember.getId(), Constants.CLUB_ROLE_MEMBER, now.minusDays(24));
        ensureClubMember(pendingClub.getId(), studentMember.getId(), Constants.CLUB_ROLE_OWNER, now.minusDays(18));
        ensureClubMember(pendingClub.getId(), studentOwner.getId(), Constants.CLUB_ROLE_MEMBER, now.minusDays(12));
        ensureClubMember(rejectedClub.getId(), studentAdmin.getId(), Constants.CLUB_ROLE_OWNER, now.minusDays(14));

        refreshClubMemberCount(approvedClub.getId(), now);
        refreshClubMemberCount(pendingClub.getId(), now);
        refreshClubMemberCount(rejectedClub.getId(), now);

        ensureCertificationRecord(approvedClub.getId(), "{\"license\":\"approved-material\"}", Constants.CERT_STATUS_APPROVED, admin.getId(), now.minusDays(29), now.minusDays(27), "Documents complete");
        ensureCertificationRecord(pendingClub.getId(), "{\"license\":\"pending-material\"}", Constants.CERT_STATUS_PENDING, null, now.minusDays(10), null, null);
        ensureCertificationRecord(rejectedClub.getId(), "{\"license\":\"rejected-material\"}", Constants.CERT_STATUS_REJECTED, admin.getId(), now.minusDays(13), now.minusDays(11), "Need clearer ownership proof");

        Activity activityUpcoming = ensureActivity(approvedClub.getId(), "Campus AI Sprint", "Two-day AI mini sprint from idea to demo.", now.plusDays(3), now.plusDays(3).plusHours(4), "Innovation Hall A201", 120, Constants.ACTIVITY_STATUS_PUBLISHED, now.minusDays(7));
        Activity activityOngoing = ensureActivity(approvedClub.getId(), "Prompt Engineering Workshop", "Hands-on workshop for student products and operations.", now.minusHours(2), now.plusHours(2), "Maker Space 302", 60, Constants.ACTIVITY_STATUS_PUBLISHED, now.minusDays(2));
        Activity activityCompleted = ensureActivity(pendingClub.getId(), "Volunteer Project Briefing", "Completed volunteer onboarding and role assignment.", now.minusDays(5), now.minusDays(5).plusHours(2), "Student Center 105", 50, Constants.ACTIVITY_STATUS_PUBLISHED, now.minusDays(9));

        ensureActivityRegistration(activityUpcoming.getId(), studentAdmin.getId(), Constants.ACTIVITY_REGISTRATION_REGISTERED, now.minusDays(1));
        ensureActivityRegistration(activityUpcoming.getId(), studentMember.getId(), Constants.ACTIVITY_REGISTRATION_CANCELLED, now.minusHours(20));
        ensureActivityRegistration(activityOngoing.getId(), studentOwner.getId(), Constants.ACTIVITY_REGISTRATION_REGISTERED, now.minusHours(8));
        ensureActivityRegistration(activityCompleted.getId(), studentOwner.getId(), Constants.ACTIVITY_REGISTRATION_REGISTERED, now.minusDays(6));

        refreshActivityRegisteredCount(activityUpcoming.getId(), now);
        refreshActivityRegisteredCount(activityOngoing.getId(), now);
        refreshActivityRegisteredCount(activityCompleted.getId(), now);

        Recruitment recruitmentOpen = ensureRecruitment(orgEnterprise.getId(), Constants.ROLE_ORGANIZATION, Constants.RECRUITMENT_TYPE_INTERNSHIP, "Campus Product Intern", "Internship for campus data analysis and product growth.", "Shanghai", now.plusDays(25), "180-250/day", Constants.RECRUITMENT_STATUS_OPEN, Constants.AUDIT_STATUS_APPROVED, now.minusDays(8));
        Recruitment recruitmentPending = ensureRecruitment(orgGovernment.getId(), Constants.ROLE_ORGANIZATION, Constants.RECRUITMENT_TYPE_COOPERATION, "City Civic Project Partner", "Need student clubs to co-run civic innovation projects.", "Hybrid", now.plusDays(22), "Project funding available", Constants.RECRUITMENT_STATUS_PUBLISHED, Constants.AUDIT_STATUS_PENDING, now.minusDays(4));
        Recruitment recruitmentRejected = ensureRecruitment(orgFoundation.getId(), Constants.ROLE_ORGANIZATION, Constants.RECRUITMENT_TYPE_TASK, "Charity Outreach Task", "Temporary outreach support for public event campaign.", "Remote", now.plusDays(12), "Task-based reward", Constants.RECRUITMENT_STATUS_PUBLISHED, Constants.AUDIT_STATUS_REJECTED, now.minusDays(6));
        Recruitment recruitmentClosed = ensureRecruitment(orgEnterprise.getId(), Constants.ROLE_ORGANIZATION, Constants.RECRUITMENT_TYPE_RECRUITMENT, "Campus Operations Specialist", "Operate community events with school clubs.", "Hangzhou", now.plusDays(10), "9k-12k", Constants.RECRUITMENT_STATUS_CLOSED, Constants.AUDIT_STATUS_APPROVED, now.minusDays(15));

        ensureRecruitmentApplication(recruitmentOpen.getId(), studentOwner.getId(), "I can support campus product pilots and student interviews.", Constants.RECRUITMENT_APPLICATION_SUBMITTED, now.minusDays(2), null, null);
        RecruitmentApplication appPending = ensureRecruitmentApplication(recruitmentOpen.getId(), studentAdmin.getId(), "Experienced in student activity operations.", Constants.RECRUITMENT_APPLICATION_PENDING, now.minusDays(1), null, null);
        ensureRecruitmentApplication(recruitmentClosed.getId(), studentMember.getId(), "I can support content and execution.", Constants.RECRUITMENT_APPLICATION_ACCEPTED, now.minusDays(12), now.minusDays(11), orgEnterprise.getId());
        ensureRecruitmentApplication(recruitmentClosed.getId(), studentOwner.getId(), "I have prior internship experience.", Constants.RECRUITMENT_APPLICATION_REJECTED, now.minusDays(12), now.minusDays(10), orgEnterprise.getId());
        ensureRecruitmentApplication(recruitmentRejected.getId(), studentMember.getId(), "Available on weekends for public service projects.", Constants.RECRUITMENT_APPLICATION_WITHDRAWN, now.minusDays(5), now.minusDays(4), orgFoundation.getId());

        KnowledgeArticle articleApproved = ensureKnowledgeArticle(approvedClub.getId(), "Club Event Retrospective Template", "Goal, execution, metrics, and next sprint actions.", studentOwner.getId(), Constants.VISIBILITY_PUBLIC, Constants.AUDIT_STATUS_APPROVED, 166, 28, now.minusDays(9));
        KnowledgeArticle articlePending = ensureKnowledgeArticle(approvedClub.getId(), "Community Collaboration SOP", "How to align club tasks, schedules, and communication with partners.", studentAdmin.getId(), Constants.VISIBILITY_PUBLIC, Constants.AUDIT_STATUS_PENDING, 24, 3, now.minusDays(3));
        KnowledgeArticle articleDraft = ensureKnowledgeArticle(pendingClub.getId(), "Volunteer Scheduling Playbook", "Draft content for volunteer scheduling and emergency handling.", studentMember.getId(), Constants.VISIBILITY_MEMBERS_ONLY, Constants.AUDIT_STATUS_DRAFT, 9, 1, now.minusDays(2));
        ensureKnowledgeArticle(rejectedClub.getId(), "Market Survey Checklist", "Checklist for campus survey quality and data cleaning.", studentAdmin.getId(), Constants.VISIBILITY_PUBLIC, Constants.AUDIT_STATUS_REJECTED, 12, 0, now.minusDays(4));

        Conversation convoRecruitment = ensureConversation(studentOwner.getId(), orgEnterprise.getId(), "recruitment", recruitmentOpen.getId(), now.minusHours(6));
        ensureMessage(convoRecruitment.getId(), studentOwner.getId(), orgEnterprise.getId(), "Hi, I submitted my application. Could we schedule a quick chat?", now.minusHours(7), true);
        ensureMessage(convoRecruitment.getId(), orgEnterprise.getId(), studentOwner.getId(), "Sure. Please share your available time tomorrow afternoon.", now.minusHours(6), false);
        Conversation convoCoop = ensureConversation(studentAdmin.getId(), orgGovernment.getId(), "recruitment", recruitmentPending.getId(), now.minusHours(2));
        ensureMessage(convoCoop.getId(), studentAdmin.getId(), orgGovernment.getId(), "Our club is interested in civic cooperation projects.", now.minusHours(3), true);
        ensureMessage(convoCoop.getId(), orgGovernment.getId(), studentAdmin.getId(), "Great. We will share the draft brief after internal review.", now.minusHours(2), false);

        ensureNotification(studentOwner.getId(), "activity", "Activity registration confirmed", "You are registered for Campus AI Sprint.", "activity", activityUpcoming.getId(), false, now.minusHours(10));
        ensureNotification(studentOwner.getId(), "message", "New message from Bluewave Tech", "Please check your recruitment conversation.", "conversation", convoRecruitment.getId(), false, now.minusHours(6));
        ensureNotification(studentAdmin.getId(), "audit", "Article still pending", "Your article is waiting for review.", "article", articlePending.getId(), true, now.minusDays(1));
        ensureNotification(studentMember.getId(), "system", "Club certification pending", "Community Service Club certification is still under review.", "club", pendingClub.getId(), false, now.minusHours(5));

        ensureReport(studentMember.getId(), Constants.REPORT_TARGET_TYPE_RECRUITMENT, recruitmentRejected.getId(), Constants.REPORT_REASON_TYPE_MISLEADING, "Compensation details are unclear and potentially misleading.", Constants.REPORT_PROCESS_STATUS_PENDING, null, null, null, now.minusDays(1));
        ensureReport(studentOwner.getId(), Constants.REPORT_TARGET_TYPE_ARTICLE, articlePending.getId(), Constants.REPORT_REASON_TYPE_SPAM, "Received repeated irrelevant messages.", Constants.REPORT_PROCESS_STATUS_PROCESSED, admin.getId(), now.minusHours(20), "Warned sender and muted thread for 24h", now.minusDays(2));
        ensureReport(studentAdmin.getId(), Constants.REPORT_TARGET_TYPE_USER, studentBanned.getId(), Constants.REPORT_REASON_TYPE_ABUSE, "Abusive language in previous discussions.", Constants.REPORT_PROCESS_STATUS_PROCESSED, admin.getId(), now.minusDays(5), "User was temporarily banned", now.minusDays(6));

        ensureRankingSnapshot("2026-03-week4", "[{\"club\":\"Nexus AI Club\",\"score\":95},{\"club\":\"Community Service Club\",\"score\":61}]", now.minusDays(21));
        ensureRankingSnapshot("2026-04-week2", "[{\"club\":\"Nexus AI Club\",\"score\":98},{\"club\":\"Community Service Club\",\"score\":64}]", now.minusDays(7));

        Tag tagAi = ensureTag("AI", "club");
        Tag tagVolunteer = ensureTag("Volunteer", "club");
        Tag tagInternship = ensureTag("Internship", "recruitment");
        Tag tagOperation = ensureTag("Operations", "recruitment");
        Tag tagPlaybook = ensureTag("Playbook", "article");

        ensureTagRelation(tagAi.getId(), "club", approvedClub.getId());
        ensureTagRelation(tagVolunteer.getId(), "club", pendingClub.getId());
        ensureTagRelation(tagInternship.getId(), "recruitment", recruitmentOpen.getId());
        ensureTagRelation(tagOperation.getId(), "recruitment", recruitmentClosed.getId());
        ensureTagRelation(tagPlaybook.getId(), "article", articleApproved.getId());
        ensureTagRelation(tagPlaybook.getId(), "article", articleDraft.getId());

        refreshTagUsageCount(tagAi.getId());
        refreshTagUsageCount(tagVolunteer.getId());
        refreshTagUsageCount(tagInternship.getId());
        refreshTagUsageCount(tagOperation.getId());
        refreshTagUsageCount(tagPlaybook.getId());

        ensureNotification(orgEnterprise.getId(), "recruitment", "New application waiting", "A new student application is waiting for your review.", "recruitment", recruitmentOpen.getId(), false, now.minusHours(3));
        ensureNotification(admin.getId(), "audit", "Pending club certification", "There is at least one pending club certification request.", "club", pendingClub.getId(), false, now.minusHours(1));
        ensureNotification(admin.getId(), "audit", "Pending recruitment audit", "There is at least one pending recruitment audit request.", "recruitment", recruitmentPending.getId(), false, now.minusHours(1));

        List<Long> touchedIds = java.util.Arrays.asList(appPending.getId(), articleApproved.getId(), recruitmentPending.getId());
        if (touchedIds.stream().anyMatch(java.util.Objects::isNull)) {
            throw new IllegalStateException("Scenario seed incomplete");
        }
    }

    private User ensureUser(
            String email,
            String rawPassword,
            String nickname,
            String role,
            String school,
            String orgType,
            String status,
            LocalDateTime createdAt
    ) {
        User existing = userMapper.findByEmail(email);
        if (existing != null) {
            return existing;
        }
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .nickname(nickname)
                .role(role)
                .school(school)
                .orgType(orgType)
                .status(status)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .lastLoginAt(createdAt.plusDays(1))
                .build();
        userMapper.insert(user);
        return userMapper.findByEmail(email);
    }

    private Club ensureClub(
            String name,
            String school,
            String description,
            Long ownerId,
            String certStatus,
            int activityScore,
            String visibility,
            LocalDateTime createdAt
    ) {
        Club existing = clubMapper.selectOne(new QueryWrapper<Club>().eq("name", name).last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        Club club = Club.builder()
                .name(name)
                .school(school)
                .description(description)
                .ownerId(ownerId)
                .certStatus(certStatus)
                .memberCount(1)
                .activityScore(activityScore)
                .visibility(visibility)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .build();
        clubMapper.insert(club);
        return clubMapper.selectById(club.getId());
    }

    private void ensureClubMember(Long clubId, Long userId, String role, LocalDateTime createdAt) {
        ClubMember existing = clubMemberMapper.selectOne(new QueryWrapper<ClubMember>()
                .eq("club_id", clubId)
                .eq("user_id", userId)
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        clubMemberMapper.insert(ClubMember.builder()
                .clubId(clubId)
                .userId(userId)
                .role(role)
                .createdAt(createdAt)
                .build());
    }

    private void refreshClubMemberCount(Long clubId, LocalDateTime updatedAt) {
        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            return;
        }
        int memberCount = Math.toIntExact(clubMemberMapper.selectCount(new QueryWrapper<ClubMember>().eq("club_id", clubId)));
        club.setMemberCount(memberCount);
        club.setUpdatedAt(updatedAt);
        clubMapper.updateById(club);
    }

    private void ensureCertificationRecord(
            Long clubId,
            String materialsJson,
            String status,
            Long reviewerId,
            LocalDateTime createdAt,
            LocalDateTime reviewedAt,
            String remark
    ) {
        ClubCertificationRecord existing = clubCertificationRecordMapper.selectOne(new QueryWrapper<ClubCertificationRecord>()
                .eq("club_id", clubId)
                .eq("status", status)
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        clubCertificationRecordMapper.insert(ClubCertificationRecord.builder()
                .clubId(clubId)
                .materialsJson(materialsJson)
                .status(status)
                .reviewerId(reviewerId)
                .reviewedAt(reviewedAt)
                .remark(remark)
                .createdAt(createdAt)
                .build());
    }

    private Activity ensureActivity(
            Long clubId,
            String title,
            String description,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String location,
            Integer capacity,
            String status,
            LocalDateTime createdAt
    ) {
        Activity existing = activityMapper.selectOne(new QueryWrapper<Activity>()
                .eq("club_id", clubId)
                .eq("title", title)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        Activity activity = Activity.builder()
                .clubId(clubId)
                .title(title)
                .description(description)
                .startTime(startTime)
                .endTime(endTime)
                .location(location)
                .capacity(capacity)
                .registeredCount(0)
                .status(status)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .build();
        activityMapper.insert(activity);
        return activityMapper.selectById(activity.getId());
    }

    private void ensureActivityRegistration(Long activityId, Long userId, String status, LocalDateTime createdAt) {
        ActivityRegistration existing = activityRegistrationMapper.selectOne(new QueryWrapper<ActivityRegistration>()
                .eq("activity_id", activityId)
                .eq("user_id", userId)
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        activityRegistrationMapper.insert(ActivityRegistration.builder()
                .activityId(activityId)
                .userId(userId)
                .status(status)
                .createdAt(createdAt)
                .build());
    }

    private void refreshActivityRegisteredCount(Long activityId, LocalDateTime updatedAt) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            return;
        }
        int registeredCount = Math.toIntExact(activityRegistrationMapper.selectCount(new QueryWrapper<ActivityRegistration>()
                .eq("activity_id", activityId)
                .eq("status", Constants.ACTIVITY_REGISTRATION_REGISTERED)));
        activity.setRegisteredCount(registeredCount);
        activity.setUpdatedAt(updatedAt);
        activityMapper.updateById(activity);
    }

    private Recruitment ensureRecruitment(
            Long publisherId,
            String publisherType,
            String type,
            String title,
            String description,
            String location,
            LocalDateTime deadline,
            String salary,
            String status,
            String auditStatus,
            LocalDateTime createdAt
    ) {
        Recruitment existing = recruitmentMapper.selectOne(new QueryWrapper<Recruitment>()
                .eq("publisher_id", publisherId)
                .eq("title", title)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        Recruitment recruitment = Recruitment.builder()
                .publisherId(publisherId)
                .publisherType(publisherType)
                .type(type)
                .title(title)
                .description(description)
                .location(location)
                .deadline(deadline)
                .salary(salary)
                .status(status)
                .auditStatus(auditStatus)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .build();
        recruitmentMapper.insert(recruitment);
        return recruitmentMapper.selectById(recruitment.getId());
    }

    private RecruitmentApplication ensureRecruitmentApplication(
            Long recruitmentId,
            Long applicantId,
            String note,
            String status,
            LocalDateTime createdAt,
            LocalDateTime reviewedAt,
            Long reviewedBy
    ) {
        RecruitmentApplication existing = recruitmentApplicationMapper.selectOne(new QueryWrapper<RecruitmentApplication>()
                .eq("recruitment_id", recruitmentId)
                .eq("applicant_id", applicantId)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        RecruitmentApplication application = RecruitmentApplication.builder()
                .recruitmentId(recruitmentId)
                .applicantId(applicantId)
                .note(note)
                .status(status)
                .reviewedAt(reviewedAt)
                .reviewedBy(reviewedBy)
                .createdAt(createdAt)
                .build();
        recruitmentApplicationMapper.insert(application);
        return recruitmentApplicationMapper.selectById(application.getId());
    }

    private KnowledgeArticle ensureKnowledgeArticle(
            Long clubId,
            String title,
            String content,
            Long authorId,
            String visibility,
            String auditStatus,
            int viewCount,
            int likeCount,
            LocalDateTime createdAt
    ) {
        KnowledgeArticle existing = knowledgeArticleMapper.selectOne(new QueryWrapper<KnowledgeArticle>()
                .eq("author_id", authorId)
                .eq("title", title)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        KnowledgeArticle article = KnowledgeArticle.builder()
                .clubId(clubId)
                .title(title)
                .content(content)
                .authorId(authorId)
                .visibility(visibility)
                .auditStatus(auditStatus)
                .viewCount(viewCount)
                .likeCount(likeCount)
                .publishedAt(createdAt)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .build();
        knowledgeArticleMapper.insert(article);
        return knowledgeArticleMapper.selectById(article.getId());
    }

    private Conversation ensureConversation(Long user1Id, Long user2Id, String sceneType, Long sceneId, LocalDateTime lastMessageAt) {
        Conversation existing = conversationMapper.selectOne(new QueryWrapper<Conversation>()
                .and(q -> q
                        .and(a -> a.eq("user1_id", user1Id).eq("user2_id", user2Id))
                        .or()
                        .and(a -> a.eq("user1_id", user2Id).eq("user2_id", user1Id)))
                .eq("scene_type", sceneType)
                .eq("scene_id", sceneId)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        Conversation conversation = Conversation.builder()
                .user1Id(user1Id)
                .user2Id(user2Id)
                .sceneType(sceneType)
                .sceneId(sceneId)
                .lastMessageAt(lastMessageAt)
                .createdAt(lastMessageAt.minusHours(1))
                .build();
        conversationMapper.insert(conversation);
        return conversationMapper.selectById(conversation.getId());
    }

    private void ensureMessage(
            Long conversationId,
            Long senderId,
            Long receiverId,
            String content,
            LocalDateTime createdAt,
            boolean isRead
    ) {
        Message existing = messageMapper.selectOne(new QueryWrapper<Message>()
                .eq("conversation_id", conversationId)
                .eq("sender_id", senderId)
                .eq("content", content)
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        messageMapper.insert(Message.builder()
                .conversationId(conversationId)
                .senderId(senderId)
                .receiverId(receiverId)
                .content(content)
                .messageType("text")
                .isRead(isRead)
                .createdAt(createdAt)
                .build());
    }

    private void ensureNotification(
            Long userId,
            String type,
            String title,
            String content,
            String bizType,
            Long bizId,
            boolean isRead,
            LocalDateTime createdAt
    ) {
        Notification existing = notificationMapper.selectOne(new QueryWrapper<Notification>()
                .eq("user_id", userId)
                .eq("title", title)
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        notificationMapper.insert(Notification.builder()
                .userId(userId)
                .type(type)
                .title(title)
                .content(content)
                .bizType(bizType)
                .bizId(bizId)
                .isRead(isRead)
                .createdAt(createdAt)
                .build());
    }

    private void ensureReport(
            Long reporterId,
            String targetType,
            Long targetId,
            String reasonType,
            String content,
            String processStatus,
            Long processorId,
            LocalDateTime processedAt,
            String resultNote,
            LocalDateTime createdAt
    ) {
        ReportRecord existing = reportRecordMapper.selectOne(new QueryWrapper<ReportRecord>()
                .eq("reporter_id", reporterId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
                .eq("reason_type", reasonType)
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        reportRecordMapper.insert(ReportRecord.builder()
                .reporterId(reporterId)
                .targetType(targetType)
                .targetId(targetId)
                .reasonType(reasonType)
                .content(content)
                .processStatus(processStatus)
                .processorId(processorId)
                .processedAt(processedAt)
                .resultNote(resultNote)
                .createdAt(createdAt)
                .build());
    }

    private void ensureRankingSnapshot(String period, String rankingData, LocalDateTime snapshotDate) {
        RankingSnapshot existing = rankingSnapshotMapper.selectByPeriod(period);
        if (existing != null) {
            return;
        }
        rankingSnapshotMapper.insert(RankingSnapshot.builder()
                .period(period)
                .rankingData(rankingData)
                .snapshotDate(snapshotDate)
                .createdAt(snapshotDate)
                .build());
    }

    private Tag ensureTag(String name, String category) {
        Tag existing = tagMapper.selectOne(new QueryWrapper<Tag>().eq("name", name).last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        Tag tag = Tag.builder()
                .name(name)
                .category(category)
                .usageCount(0)
                .createdAt(LocalDateTime.now())
                .build();
        tagMapper.insert(tag);
        return tagMapper.selectById(tag.getId());
    }

    private void ensureTagRelation(Long tagId, String targetType, Long targetId) {
        TagRelation existing = tagRelationMapper.selectOne(new QueryWrapper<TagRelation>()
                .eq("tag_id", tagId)
                .eq("target_type", targetType)
                .eq("target_id", targetId)
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        tagRelationMapper.insert(TagRelation.builder()
                .tagId(tagId)
                .targetType(targetType)
                .targetId(targetId)
                .build());
    }

    private void refreshTagUsageCount(Long tagId) {
        Tag tag = tagMapper.selectById(tagId);
        if (tag == null) {
            return;
        }
        int usage = Math.toIntExact(tagRelationMapper.selectCount(new QueryWrapper<TagRelation>().eq("tag_id", tagId)));
        tag.setUsageCount(usage);
        tagMapper.updateById(tag);
    }
}
