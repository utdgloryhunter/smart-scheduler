package com.splitsmart.api.controller;

import com.splitsmart.api.dto.group.AddGroupMembersRequest;
import com.splitsmart.api.dto.group.CreateGroupRequest;
import com.splitsmart.api.dto.group.GroupDetailResponse;
import com.splitsmart.api.dto.group.GroupInvitePreviewResponse;
import com.splitsmart.api.dto.group.GroupSummaryResponse;
import com.splitsmart.api.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping
    public List<GroupSummaryResponse> listGroups(@AuthenticationPrincipal UserDetails principal) {
        return groupService.listGroups(principal.getUsername());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupDetailResponse createGroup(@Valid @RequestBody CreateGroupRequest request,
                                           @AuthenticationPrincipal UserDetails principal) {
        return groupService.createGroup(request, principal.getUsername());
    }

    @GetMapping("/{groupId}")
    public GroupDetailResponse getGroup(@PathVariable Long groupId,
                                        @AuthenticationPrincipal UserDetails principal) {
        return groupService.getGroup(groupId, principal.getUsername());
    }

    @GetMapping("/invites/{inviteCode}")
    public GroupInvitePreviewResponse getInvitePreview(@PathVariable String inviteCode,
                                                       @AuthenticationPrincipal UserDetails principal) {
        String email = principal == null ? null : principal.getUsername();
        return groupService.getInvitePreview(inviteCode, email);
    }

    @PostMapping("/invites/{inviteCode}/accept")
    public GroupDetailResponse acceptInvite(@PathVariable String inviteCode,
                                            @AuthenticationPrincipal UserDetails principal) {
        return groupService.acceptInvite(inviteCode, principal.getUsername());
    }

    @PostMapping("/{groupId}/members")
    public GroupDetailResponse addMembers(@PathVariable Long groupId,
                                          @Valid @RequestBody AddGroupMembersRequest request,
                                          @AuthenticationPrincipal UserDetails principal) {
        return groupService.addMembers(groupId, request, principal.getUsername());
    }

    @DeleteMapping("/{groupId}/members/{memberId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@PathVariable Long groupId,
                             @PathVariable Long memberId,
                             @AuthenticationPrincipal UserDetails principal) {
        groupService.removeMember(groupId, memberId, principal.getUsername());
    }
}
