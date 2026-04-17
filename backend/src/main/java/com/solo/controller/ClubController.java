package com.solo.controller;

import com.solo.common.ApiResponse;
import com.solo.common.Constants;
import com.solo.entity.Club;
import com.solo.entity.ClubMember;
import com.solo.service.ClubService;
import com.solo.service.ClubCertificationService;
import com.solo.utils.AuthUtils;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/clubs")
@AllArgsConstructor
public class ClubController {

    private final ClubService clubService;
    private final ClubCertificationService clubCertificationService;

    @GetMapping
    public ApiResponse<?> listClubs(@RequestParam(required = false) String school,
                                     @RequestParam(required = false) String keyword) {
        List<Club> clubs = clubService.searchClubs(keyword, school);
        return ApiResponse.success(clubs);
    }

    @GetMapping("/{id}")
    public ApiResponse<?> getClubDetail(@PathVariable Long id) {
        Club club = clubService.getClubDetail(id);
        if (club == null) {
            return ApiResponse.error(404, "Club not found");
        }
        return ApiResponse.success(club);
    }

    @PostMapping
    public ApiResponse<?> createClub(@RequestBody Club club) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        Club created = clubService.createClub(club, userId);
        return ApiResponse.success(created, "Club created successfully");
    }

    @PutMapping("/{id}")
    public ApiResponse<?> updateClub(@PathVariable Long id, @RequestBody Club club) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        Club updated = clubService.updateClub(id, club, userId);
        return ApiResponse.success(updated, "Club updated successfully");
    }

    @PostMapping("/{id}/join")
    public ApiResponse<?> joinClub(@PathVariable Long id) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        clubService.joinClub(id, userId);
        return ApiResponse.success(null, "Joined club successfully");
    }

    @PostMapping("/{id}/leave")
    public ApiResponse<?> leaveClub(@PathVariable Long id) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        clubService.leaveClub(id, userId);
        return ApiResponse.success(null, "Left club successfully");
    }

    @GetMapping("/search")
    public ApiResponse<?> searchClubs(@RequestParam String keyword) {
        List<Club> clubs = clubService.lambdaQuery()
                .like(Club::getName, keyword)
                .list();
        return ApiResponse.success(clubs);
    }

    @GetMapping("/my")
    public ApiResponse<?> myClubs() {
        Long userId = AuthUtils.currentUserId();
        return ApiResponse.success(clubService.getUserClubs(userId));
    }

    @GetMapping("/{id}/members")
    public ApiResponse<?> listClubMembers(@PathVariable Long id) {
        List<ClubMember> members = clubService.listMembers(id);
        return ApiResponse.success(members);
    }

    @PostMapping("/{id}/members/{memberUserId}/role")
    public ApiResponse<?> updateMemberRole(@PathVariable Long id,
                                           @PathVariable Long memberUserId,
                                           @RequestParam String role) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        clubService.updateMemberRole(id, memberUserId, role, userId);
        return ApiResponse.success(null, "Member role updated");
    }

    @DeleteMapping("/{id}/members/{memberUserId}")
    public ApiResponse<?> removeMember(@PathVariable Long id, @PathVariable Long memberUserId) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        clubService.removeMember(id, memberUserId, userId);
        return ApiResponse.success(null, "Member removed");
    }

    @PostMapping("/{id}/certifications")
    public ApiResponse<?> submitCertification(@PathVariable Long id, @RequestBody Map<String, Object> materials) {
        AuthUtils.requireRole(Constants.ROLE_STUDENT);
        Long userId = AuthUtils.currentUserId();
        clubCertificationService.submitCertification(id, userId, materials);
        return ApiResponse.success(null, "Certification submitted");
    }

    @GetMapping("/{id}/certifications")
    public ApiResponse<?> getCertificationRecord(@PathVariable Long id) {
        return ApiResponse.success(clubCertificationService.getCertificationRecord(id));
    }
}
