package com.solo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.solo.common.BusinessException;
import com.solo.common.Constants;
import com.solo.entity.Club;
import com.solo.entity.ClubMember;
import com.solo.mapper.ClubMapper;
import com.solo.mapper.ClubMemberMapper;
import com.solo.service.ClubService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class ClubServiceImpl extends ServiceImpl<ClubMapper, Club> implements ClubService {

    private final ClubMapper clubMapper;
    private final ClubMemberMapper clubMemberMapper;

    @Override
    public Club createClub(Club club, Long ownerId) {
        if (club.getName() == null || club.getName().isBlank()) {
            throw new BusinessException("Club name is required");
        }
        club.setCreatedAt(LocalDateTime.now());
        club.setUpdatedAt(LocalDateTime.now());
        club.setOwnerId(ownerId);
        club.setCertStatus(Constants.CERT_STATUS_PENDING);
        club.setMemberCount(1);
        club.setActivityScore(0);
        if (club.getVisibility() == null) {
            club.setVisibility(Constants.VISIBILITY_PUBLIC);
        } else if (!Constants.VISIBILITY_PUBLIC.equals(club.getVisibility())
                && !Constants.VISIBILITY_PRIVATE.equals(club.getVisibility())) {
            throw new BusinessException("Unsupported visibility");
        }
        save(club);

        ClubMember member = ClubMember.builder()
                .clubId(club.getId())
                .userId(ownerId)
                .role(Constants.CLUB_ROLE_OWNER)
                .createdAt(LocalDateTime.now())
                .build();
        clubMemberMapper.insert(member);
        return club;
    }

    @Override
    public Club getClubDetail(Long id) {
        return getById(id);
    }

    @Override
    public List<Club> searchClubs(String keyword, String school) {
        return clubMapper.searchBySchoolAndName(school, keyword);
    }

    @Override
    public List<Club> getUserClubs(Long userId) {
        List<Long> clubIds = clubMemberMapper.findByUserId(userId).stream().map(ClubMember::getClubId).toList();
        if (clubIds.isEmpty()) {
            return List.of();
        }
        return lambdaQuery().in(Club::getId, clubIds).orderByDesc(Club::getCreatedAt).list();
    }

    @Override
    public void joinClub(Long clubId, Long userId) {
        Club club = getById(clubId);
        if (club == null) {
            throw new BusinessException(404, "Club not found");
        }
        boolean exists = clubMemberMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ClubMember>()
                        .eq("club_id", clubId)
                        .eq("user_id", userId)
        ) > 0;
        if (exists) {
            return;
        }
        clubMemberMapper.insert(ClubMember.builder()
                .clubId(clubId)
                .userId(userId)
                .role(Constants.CLUB_ROLE_MEMBER)
                .createdAt(LocalDateTime.now())
                .build());
        club.setMemberCount((club.getMemberCount() == null ? 0 : club.getMemberCount()) + 1);
        club.setUpdatedAt(LocalDateTime.now());
        updateById(club);
    }

    @Override
    public void leaveClub(Long clubId, Long userId) {
        Club club = getById(clubId);
        if (club == null) {
            throw new BusinessException(404, "Club not found");
        }
        ClubMember membership = clubMemberMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ClubMember>()
                        .eq("club_id", clubId)
                        .eq("user_id", userId)
        );
        if (membership == null) {
            return;
        }
        if (Constants.CLUB_ROLE_OWNER.equals(membership.getRole())) {
            throw new BusinessException(400, "Club owner cannot leave directly");
        }
        clubMemberMapper.deleteById(membership.getId());
        int current = club.getMemberCount() == null ? 0 : club.getMemberCount();
        club.setMemberCount(Math.max(0, current - 1));
        club.setUpdatedAt(LocalDateTime.now());
        updateById(club);
    }

    @Override
    public Club updateClub(Long clubId, Club club, Long operatorUserId) {
        Club existing = getById(clubId);
        if (existing == null) {
            throw new BusinessException(404, "Club not found");
        }
        requireClubAdminOrOwner(clubId, operatorUserId);
        if (club.getName() != null) {
            if (club.getName().isBlank()) {
                throw new BusinessException("Club name cannot be blank");
            }
            existing.setName(club.getName());
        }
        if (club.getSchool() != null) {
            existing.setSchool(club.getSchool());
        }
        if (club.getDescription() != null) {
            existing.setDescription(club.getDescription());
        }
        if (club.getAvatar() != null) {
            existing.setAvatar(club.getAvatar());
        }
        if (club.getVisibility() != null) {
            if (!Constants.VISIBILITY_PUBLIC.equals(club.getVisibility())
                    && !Constants.VISIBILITY_PRIVATE.equals(club.getVisibility())) {
                throw new BusinessException("Unsupported visibility");
            }
            existing.setVisibility(club.getVisibility());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        updateById(existing);
        return existing;
    }

    @Override
    public List<ClubMember> listMembers(Long clubId) {
        Club club = getById(clubId);
        if (club == null) {
            throw new BusinessException(404, "Club not found");
        }
        return clubMemberMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ClubMember>()
                        .eq("club_id", clubId)
                        .orderByAsc("created_at")
        );
    }

    @Override
    public void updateMemberRole(Long clubId, Long memberUserId, String role, Long operatorUserId) {
        Club club = getById(clubId);
        if (club == null) {
            throw new BusinessException(404, "Club not found");
        }
        if (!operatorUserId.equals(club.getOwnerId())) {
            throw new BusinessException(403, "Only club owner can update member role");
        }
        if (!Constants.CLUB_ROLE_ADMIN.equals(role) && !Constants.CLUB_ROLE_MEMBER.equals(role)) {
            throw new BusinessException("role must be admin or member");
        }
        ClubMember targetMembership = findMembership(clubId, memberUserId);
        if (targetMembership == null) {
            throw new BusinessException(404, "Club member not found");
        }
        if (Constants.CLUB_ROLE_OWNER.equals(targetMembership.getRole())) {
            throw new BusinessException(400, "Cannot change owner role");
        }
        targetMembership.setRole(role);
        clubMemberMapper.updateById(targetMembership);
    }

    @Override
    public void removeMember(Long clubId, Long memberUserId, Long operatorUserId) {
        Club club = getById(clubId);
        if (club == null) {
            throw new BusinessException(404, "Club not found");
        }
        ClubMember operatorMembership = findMembership(clubId, operatorUserId);
        ClubMember targetMembership = findMembership(clubId, memberUserId);
        if (targetMembership == null) {
            return;
        }
        if (Constants.CLUB_ROLE_OWNER.equals(targetMembership.getRole())) {
            throw new BusinessException(400, "Cannot remove owner");
        }
        boolean isOwner = operatorUserId.equals(club.getOwnerId());
        boolean isAdmin = operatorMembership != null && Constants.CLUB_ROLE_ADMIN.equals(operatorMembership.getRole());
        if (!isOwner && !isAdmin) {
            throw new BusinessException(403, "Only club owner/admin can remove members");
        }
        if (isAdmin && Constants.CLUB_ROLE_ADMIN.equals(targetMembership.getRole())) {
            throw new BusinessException(403, "Club admin cannot remove another admin");
        }
        if (operatorUserId.equals(memberUserId)) {
            throw new BusinessException(400, "Please use leave endpoint to quit club");
        }
        clubMemberMapper.deleteById(targetMembership.getId());
        int current = club.getMemberCount() == null ? 0 : club.getMemberCount();
        club.setMemberCount(Math.max(0, current - 1));
        club.setUpdatedAt(LocalDateTime.now());
        updateById(club);
    }

    @Override
    public List<Club> pendingCertification() {
        return lambdaQuery()
                .eq(Club::getCertStatus, Constants.CERT_STATUS_PENDING)
                .orderByAsc(Club::getCreatedAt)
                .list();
    }

    @Override
    public void auditCertification(Long clubId, String certStatus) {
        if (!Constants.CERT_STATUS_APPROVED.equals(certStatus)
                && !Constants.CERT_STATUS_REJECTED.equals(certStatus)) {
            throw new BusinessException("certStatus must be approved or rejected");
        }
        Club club = getById(clubId);
        if (club == null) {
            throw new BusinessException(404, "Club not found");
        }
        club.setCertStatus(certStatus);
        club.setUpdatedAt(LocalDateTime.now());
        updateById(club);
    }

    private ClubMember findMembership(Long clubId, Long userId) {
        return clubMemberMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ClubMember>()
                        .eq("club_id", clubId)
                        .eq("user_id", userId)
        );
    }

    private void requireClubAdminOrOwner(Long clubId, Long operatorUserId) {
        ClubMember membership = findMembership(clubId, operatorUserId);
        boolean isOwner = membership != null && Constants.CLUB_ROLE_OWNER.equals(membership.getRole());
        boolean isAdmin = membership != null && Constants.CLUB_ROLE_ADMIN.equals(membership.getRole());
        if (!isOwner && !isAdmin) {
            throw new BusinessException(403, "Only club owner/admin can update club");
        }
    }
}
