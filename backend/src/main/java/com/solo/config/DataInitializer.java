package com.solo.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.solo.common.Constants;
import com.solo.entity.Activity;
import com.solo.entity.ActivityRegistration;
import com.solo.entity.Club;
import com.solo.entity.ClubMember;
import com.solo.entity.Conversation;
import com.solo.entity.KnowledgeArticle;
import com.solo.entity.Message;
import com.solo.entity.Recruitment;
import com.solo.entity.RecruitmentApplication;
import com.solo.entity.User;
import com.solo.mapper.ActivityMapper;
import com.solo.mapper.ActivityRegistrationMapper;
import com.solo.mapper.ClubMapper;
import com.solo.mapper.ClubMemberMapper;
import com.solo.mapper.ConversationMapper;
import com.solo.mapper.KnowledgeArticleMapper;
import com.solo.mapper.MessageMapper;
import com.solo.mapper.RecruitmentApplicationMapper;
import com.solo.mapper.RecruitmentMapper;
import com.solo.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final ClubMapper clubMapper;
    private final ClubMemberMapper clubMemberMapper;
    private final ActivityMapper activityMapper;
    private final ActivityRegistrationMapper activityRegistrationMapper;
    private final RecruitmentMapper recruitmentMapper;
    private final RecruitmentApplicationMapper recruitmentApplicationMapper;
    private final KnowledgeArticleMapper knowledgeArticleMapper;
    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        migrateRecruitmentApplicationTable();
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);

        // Seed test accounts:
        // admin@solo.local / admin123456
        // student1@solo.local, student2@solo.local, student3@solo.local / 12345678
        // org1@solo.local, org2@solo.local / 12345678
        User admin = ensureUser("admin@solo.local", "admin123456", "平台管理员", Constants.ROLE_ADMIN, null, null);
        User studentA = ensureUser("student1@solo.local", "12345678", "林青", Constants.ROLE_STUDENT, "华东理工大学", null);
        User studentB = ensureUser("student2@solo.local", "12345678", "周野", Constants.ROLE_STUDENT, "上海大学", null);
        User studentC = ensureUser("student3@solo.local", "12345678", "王宁", Constants.ROLE_STUDENT, "复旦大学", null);
        User orgA = ensureUser("org1@solo.local", "12345678", "海纳科技", Constants.ROLE_ORGANIZATION, null, "enterprise");
        User orgB = ensureUser("org2@solo.local", "12345678", "青禾基金会", Constants.ROLE_ORGANIZATION, null, "ngo");

        Club aiClub = ensureClub(
                "AI创新社",
                "华东理工大学",
                "聚焦大模型应用、产品实战与跨社团协作。",
                studentA.getId(),
                Constants.CERT_STATUS_APPROVED,
                88,
                now.minusDays(30)
        );
        Club productClub = ensureClub(
                "校园产品研究会",
                "上海大学",
                "以真实问题驱动产品设计与用户研究。",
                studentB.getId(),
                Constants.CERT_STATUS_APPROVED,
                74,
                now.minusDays(24)
        );
        Club volunteerClub = ensureClub(
                "城市志愿行动社",
                "复旦大学",
                "连接公益组织和高校志愿者，组织长期项目。",
                studentC.getId(),
                Constants.CERT_STATUS_PENDING,
                63,
                now.minusDays(18)
        );

        ensureClubMember(aiClub.getId(), studentA.getId(), Constants.CLUB_ROLE_OWNER, now.minusDays(30));
        ensureClubMember(aiClub.getId(), studentB.getId(), Constants.CLUB_ROLE_ADMIN, now.minusDays(26));
        ensureClubMember(aiClub.getId(), studentC.getId(), Constants.CLUB_ROLE_MEMBER, now.minusDays(20));
        ensureClubMember(productClub.getId(), studentB.getId(), Constants.CLUB_ROLE_OWNER, now.minusDays(24));
        ensureClubMember(productClub.getId(), studentA.getId(), Constants.CLUB_ROLE_MEMBER, now.minusDays(19));
        ensureClubMember(volunteerClub.getId(), studentC.getId(), Constants.CLUB_ROLE_OWNER, now.minusDays(18));

        refreshClubMemberCount(aiClub.getId());
        refreshClubMemberCount(productClub.getId());
        refreshClubMemberCount(volunteerClub.getId());

        Activity activity1 = ensureActivity(
                aiClub.getId(),
                "AI校园助手实战工作坊",
                "从需求拆解到原型搭建，完成一个可演示的校园助手。",
                now.plusDays(3),
                now.plusDays(3).plusHours(3),
                "信息楼 A201",
                80,
                Constants.ACTIVITY_STATUS_PUBLISHED
        );
        Activity activity2 = ensureActivity(
                productClub.getId(),
                "产品需求评审夜",
                "围绕社团管理、活动报名、招募投递做需求评审。",
                now.plusDays(5),
                now.plusDays(5).plusHours(2),
                "学生中心 304",
                60,
                Constants.ACTIVITY_STATUS_PUBLISHED
        );
        Activity activity3 = ensureActivity(
                volunteerClub.getId(),
                "周末公益行动动员会",
                "组织社区志愿服务并分配项目角色。",
                now.plusDays(7),
                now.plusDays(7).plusHours(2),
                "综合楼 102",
                120,
                Constants.ACTIVITY_STATUS_PUBLISHED
        );

        ensureActivityRegistration(activity1.getId(), studentB.getId(), Constants.ACTIVITY_REGISTRATION_REGISTERED, now.minusDays(1));
        ensureActivityRegistration(activity1.getId(), studentC.getId(), Constants.ACTIVITY_REGISTRATION_REGISTERED, now.minusHours(10));
        ensureActivityRegistration(activity2.getId(), studentA.getId(), Constants.ACTIVITY_REGISTRATION_REGISTERED, now.minusHours(5));

        updateActivityRegisteredCount(activity1.getId());
        updateActivityRegisteredCount(activity2.getId());
        updateActivityRegisteredCount(activity3.getId());

        Recruitment rec1 = ensureRecruitment(
                orgA.getId(),
                Constants.ROLE_ORGANIZATION,
                Constants.RECRUITMENT_TYPE_INTERNSHIP,
                "AIGC 产品实习生（校园场景）",
                "参与校园场景产品定义、提示词实验与数据分析。",
                "上海",
                now.plusDays(20),
                "180-250/天",
                Constants.RECRUITMENT_STATUS_PUBLISHED,
                Constants.AUDIT_STATUS_APPROVED,
                now.minusDays(6)
        );
        Recruitment rec2 = ensureRecruitment(
                orgA.getId(),
                Constants.ROLE_ORGANIZATION,
                Constants.RECRUITMENT_TYPE_RECRUITMENT,
                "社区运营校招（社团方向）",
                "负责社团合作增长、校园活动共建和内容运营。",
                "上海/杭州",
                now.plusDays(28),
                "10k-15k",
                Constants.RECRUITMENT_STATUS_PUBLISHED,
                Constants.AUDIT_STATUS_APPROVED,
                now.minusDays(4)
        );
        Recruitment rec3 = ensureRecruitment(
                orgB.getId(),
                Constants.ROLE_ORGANIZATION,
                Constants.RECRUITMENT_TYPE_COOPERATION,
                "公益项目合作伙伴招募",
                "联合高校社团共建城市公益项目，支持资源与导师。",
                "全国",
                now.plusDays(35),
                "项目制合作",
                Constants.RECRUITMENT_STATUS_PUBLISHED,
                Constants.AUDIT_STATUS_APPROVED,
                now.minusDays(2)
        );

        ensureRecruitmentApplication(rec1.getId(), studentA.getId(), "有产品原型和活动组织经验，期待参与。", Constants.RECRUITMENT_APPLICATION_SUBMITTED, now.minusDays(2));
        ensureRecruitmentApplication(rec2.getId(), studentB.getId(), "擅长社群运营，希望进一步沟通。", Constants.RECRUITMENT_APPLICATION_SUBMITTED, now.minusDays(1));
        ensureRecruitmentApplication(rec3.getId(), studentC.getId(), "有长期志愿服务经验，可投入执行。", Constants.RECRUITMENT_APPLICATION_SUBMITTED, now.minusHours(12));

        ensureKnowledgeArticle(
                aiClub.getId(),
                "社团活动复盘模板",
                "包含目标拆解、执行问题、数据复盘和迭代计划四个模块。",
                studentA.getId(),
                Constants.VISIBILITY_PUBLIC,
                Constants.AUDIT_STATUS_APPROVED,
                now.minusDays(7)
        );
        ensureKnowledgeArticle(
                productClub.getId(),
                "校园需求访谈 SOP",
                "从访谈提纲、样本选择到洞察整理的完整流程。",
                studentB.getId(),
                Constants.VISIBILITY_PUBLIC,
                Constants.AUDIT_STATUS_APPROVED,
                now.minusDays(5)
        );
        ensureKnowledgeArticle(
                volunteerClub.getId(),
                "志愿项目排班指南",
                "通过角色分层与时段管理提升志愿行动到场率。",
                studentC.getId(),
                Constants.VISIBILITY_PUBLIC,
                Constants.AUDIT_STATUS_DRAFT,
                now.minusDays(3)
        );

        Conversation conv1 = ensureConversation(studentA.getId(), orgA.getId(), "recruitment", rec1.getId(), now.minusHours(8));
        ensureMessage(conv1.getId(), studentA.getId(), orgA.getId(), "您好，我已投递 AIGC 产品实习，希望了解面试安排。", now.minusHours(8));
        ensureMessage(conv1.getId(), orgA.getId(), studentA.getId(), "收到，明天下午可以进行线上沟通。", now.minusHours(7));

        Conversation conv2 = ensureConversation(studentC.getId(), orgB.getId(), "recruitment", rec3.getId(), now.minusHours(4));
        ensureMessage(conv2.getId(), studentC.getId(), orgB.getId(), "我对公益合作项目很感兴趣，可参与周末执行。", now.minusHours(4));
        ensureMessage(conv2.getId(), orgB.getId(), studentC.getId(), "欢迎加入，我们稍后发项目说明文档。", now.minusHours(3));

        // Keep admin referenced to avoid future accidental cleanup optimizations.
        if (admin.getId() == null) {
            throw new IllegalStateException("Admin seed failed");
        }
    }

    private User ensureUser(
            String email,
            String rawPassword,
            String nickname,
            String role,
            String school,
            String orgType
    ) {
        User existing = userMapper.findByEmail(email);
        if (existing != null) {
            return existing;
        }
        LocalDateTime now = LocalDateTime.now();
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .nickname(nickname)
                .role(role)
                .school(school)
                .orgType(orgType)
                .status(Constants.USER_STATUS_ACTIVE)
                .createdAt(now)
                .updatedAt(now)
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
            Integer activityScore,
            LocalDateTime createdAt
    ) {
        Club existing = clubMapper.selectOne(
                new QueryWrapper<Club>().eq("name", name).last("LIMIT 1")
        );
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
                .visibility(Constants.VISIBILITY_PUBLIC)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .build();
        clubMapper.insert(club);
        return clubMapper.selectById(club.getId());
    }

    private void ensureClubMember(Long clubId, Long userId, String role, LocalDateTime createdAt) {
        ClubMember existing = clubMemberMapper.selectOne(
                new QueryWrapper<ClubMember>()
                        .eq("club_id", clubId)
                        .eq("user_id", userId)
                        .last("LIMIT 1")
        );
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

    private void refreshClubMemberCount(Long clubId) {
        Club club = clubMapper.selectById(clubId);
        if (club == null) {
            return;
        }
        int count = Math.toIntExact(clubMemberMapper.selectCount(new QueryWrapper<ClubMember>().eq("club_id", clubId)));
        club.setMemberCount(count);
        club.setUpdatedAt(LocalDateTime.now());
        clubMapper.updateById(club);
    }

    private Activity ensureActivity(
            Long clubId,
            String title,
            String description,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String location,
            Integer capacity,
            String status
    ) {
        Activity existing = activityMapper.selectOne(
                new QueryWrapper<Activity>()
                        .eq("club_id", clubId)
                        .eq("title", title)
                        .last("LIMIT 1")
        );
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
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        activityMapper.insert(activity);
        return activityMapper.selectById(activity.getId());
    }

    private void ensureActivityRegistration(Long activityId, Long userId, String status, LocalDateTime createdAt) {
        ActivityRegistration existing = activityRegistrationMapper.selectOne(
                new QueryWrapper<ActivityRegistration>()
                        .eq("activity_id", activityId)
                        .eq("user_id", userId)
                        .last("LIMIT 1")
        );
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

    private void updateActivityRegisteredCount(Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            return;
        }
        int count = Math.toIntExact(activityRegistrationMapper.selectCount(
                new QueryWrapper<ActivityRegistration>()
                        .eq("activity_id", activityId)
                        .eq("status", Constants.ACTIVITY_REGISTRATION_REGISTERED)
        ));
        activity.setRegisteredCount(count);
        activity.setUpdatedAt(LocalDateTime.now());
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
        Recruitment existing = recruitmentMapper.selectOne(
                new QueryWrapper<Recruitment>()
                        .eq("publisher_id", publisherId)
                        .eq("title", title)
                        .last("LIMIT 1")
        );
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

    private void ensureRecruitmentApplication(
            Long recruitmentId,
            Long applicantId,
            String note,
            String status,
            LocalDateTime createdAt
    ) {
        RecruitmentApplication existing = recruitmentApplicationMapper.selectOne(
                new QueryWrapper<RecruitmentApplication>()
                        .eq("recruitment_id", recruitmentId)
                        .eq("applicant_id", applicantId)
                        .last("LIMIT 1")
        );
        if (existing != null) {
            return;
        }
        recruitmentApplicationMapper.insert(RecruitmentApplication.builder()
                .recruitmentId(recruitmentId)
                .applicantId(applicantId)
                .note(note)
                .status(status)
                .createdAt(createdAt)
                .build());
    }

    private void ensureKnowledgeArticle(
            Long clubId,
            String title,
            String content,
            Long authorId,
            String visibility,
            String auditStatus,
            LocalDateTime publishedAt
    ) {
        KnowledgeArticle existing = knowledgeArticleMapper.selectOne(
                new QueryWrapper<KnowledgeArticle>()
                        .eq("club_id", clubId)
                        .eq("title", title)
                        .last("LIMIT 1")
        );
        if (existing != null) {
            return;
        }
        knowledgeArticleMapper.insert(KnowledgeArticle.builder()
                .clubId(clubId)
                .title(title)
                .content(content)
                .authorId(authorId)
                .visibility(visibility)
                .auditStatus(auditStatus)
                .viewCount(0)
                .likeCount(0)
                .publishedAt(publishedAt)
                .createdAt(publishedAt)
                .updatedAt(publishedAt)
                .build());
    }

    private Conversation ensureConversation(
            Long user1Id,
            Long user2Id,
            String sceneType,
            Long sceneId,
            LocalDateTime lastMessageAt
    ) {
        Conversation existing = conversationMapper.selectOne(
                new QueryWrapper<Conversation>()
                        .and(q -> q
                                .and(a -> a.eq("user1_id", user1Id).eq("user2_id", user2Id))
                                .or()
                                .and(a -> a.eq("user1_id", user2Id).eq("user2_id", user1Id)))
                        .eq("scene_type", sceneType)
                        .eq("scene_id", sceneId)
                        .last("LIMIT 1")
        );
        if (existing != null) {
            return existing;
        }
        Conversation conversation = Conversation.builder()
                .user1Id(user1Id)
                .user2Id(user2Id)
                .sceneType(sceneType)
                .sceneId(sceneId)
                .lastMessageAt(lastMessageAt)
                .createdAt(lastMessageAt)
                .build();
        conversationMapper.insert(conversation);
        return conversationMapper.selectById(conversation.getId());
    }

    private void ensureMessage(
            Long conversationId,
            Long senderId,
            Long receiverId,
            String content,
            LocalDateTime createdAt
    ) {
        Message existing = messageMapper.selectOne(
                new QueryWrapper<Message>()
                        .eq("conversation_id", conversationId)
                        .eq("sender_id", senderId)
                        .eq("content", content)
                        .last("LIMIT 1")
        );
        if (existing != null) {
            return;
        }
        messageMapper.insert(Message.builder()
                .conversationId(conversationId)
                .senderId(senderId)
                .receiverId(receiverId)
                .content(content)
                .messageType("text")
                .isRead(Boolean.FALSE)
                .createdAt(createdAt)
                .build());
    }

    private void migrateRecruitmentApplicationTable() {
        try {
            Integer reviewedAtExists = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'recruitment_application' AND column_name = 'reviewed_at'",
                    Integer.class);
            if (reviewedAtExists != null && reviewedAtExists == 0) {
                jdbcTemplate.execute("ALTER TABLE recruitment_application ADD COLUMN reviewed_at DATETIME");
            }
        } catch (Exception ignore) {}

        try {
            Integer reviewedByExists = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'recruitment_application' AND column_name = 'reviewed_by'",
                    Integer.class);
            if (reviewedByExists != null && reviewedByExists == 0) {
                jdbcTemplate.execute("ALTER TABLE recruitment_application ADD COLUMN reviewed_by BIGINT");
            }
        } catch (Exception ignore) {}

        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS tag (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                    "name VARCHAR(64) NOT NULL UNIQUE, " +
                    "category VARCHAR(64), " +
                    "usage_count INT NOT NULL DEFAULT 0, " +
                    "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        } catch (Exception ignore) {}

        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS tag_relation (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                    "tag_id BIGINT NOT NULL, " +
                    "target_type VARCHAR(64) NOT NULL, " +
                    "target_id BIGINT NOT NULL, " +
                    "UNIQUE KEY uk_tag_target (tag_id, target_type, target_id), " +
                    "KEY idx_target (target_type, target_id))");
        } catch (Exception ignore) {}

        seedDefaultTags();
    }

    private void seedDefaultTags() {
        String[] recruitmentTags = {"远程", "技术", "产品", "设计", "运营", "市场", "实习", "校招"};
        String[] clubTags = {"技术", "公益", "学术", "体育", "艺术", "创业"};
        String[] activityTags = {"线上", "线下", "讲座", "工作坊", "竞赛", "志愿者"};

        try {
            for (String name : recruitmentTags) {
                Integer exists = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM tag WHERE name = ?", Integer.class, name);
                if (exists != null && exists == 0) {
                    jdbcTemplate.update("INSERT INTO tag (name, category, usage_count, created_at) VALUES (?, 'recruitment', 0, NOW())", name);
                }
            }
            for (String name : clubTags) {
                Integer exists = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM tag WHERE name = ?", Integer.class, name);
                if (exists != null && exists == 0) {
                    jdbcTemplate.update("INSERT INTO tag (name, category, usage_count, created_at) VALUES (?, 'club', 0, NOW())", name);
                }
            }
            for (String name : activityTags) {
                Integer exists = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM tag WHERE name = ?", Integer.class, name);
                if (exists != null && exists == 0) {
                    jdbcTemplate.update("INSERT INTO tag (name, category, usage_count, created_at) VALUES (?, 'activity', 0, NOW())", name);
                }
            }
        } catch (Exception ignore) {}
    }
}
