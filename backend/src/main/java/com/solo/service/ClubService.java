package com.solo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.solo.entity.Club;
import com.solo.entity.ClubMember;

import java.util.List;

public interface ClubService extends IService<Club> {
    Club createClub(Club club, Long ownerId);
    Club getClubDetail(Long id);
    List<Club> searchClubs(String keyword, String school);
    List<Club> getUserClubs(Long userId);
    void joinClub(Long clubId, Long userId);
    void leaveClub(Long clubId, Long userId);
    Club updateClub(Long clubId, Club club, Long operatorUserId);
    List<ClubMember> listMembers(Long clubId);
    void updateMemberRole(Long clubId, Long memberUserId, String role, Long operatorUserId);
    void removeMember(Long clubId, Long memberUserId, Long operatorUserId);
    List<Club> pendingCertification();
    void auditCertification(Long clubId, String certStatus);
}
