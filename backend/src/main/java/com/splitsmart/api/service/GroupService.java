package com.splitsmart.api.service;

import com.splitsmart.api.dto.dashboard.ActivityItemResponse;
import com.splitsmart.api.dto.expense.ExpenseResponse;
import com.splitsmart.api.dto.expense.SettlementSuggestionResponse;
import com.splitsmart.api.dto.group.AddGroupMembersRequest;
import com.splitsmart.api.dto.group.CreateGroupRequest;
import com.splitsmart.api.dto.group.GroupBalanceResponse;
import com.splitsmart.api.dto.group.GroupDetailResponse;
import com.splitsmart.api.dto.group.GroupInvitePreviewResponse;
import com.splitsmart.api.dto.group.GroupMemberResponse;
import com.splitsmart.api.dto.group.GroupSummaryResponse;
import com.splitsmart.api.entity.AppUser;
import com.splitsmart.api.entity.ExpenseGroup;
import com.splitsmart.api.entity.GroupMember;
import com.splitsmart.api.entity.enums.ActivityEventType;
import com.splitsmart.api.entity.enums.GroupRole;
import com.splitsmart.api.entity.enums.NotificationType;
import com.splitsmart.api.exception.BadRequestException;
import com.splitsmart.api.exception.ResourceNotFoundException;
import com.splitsmart.api.exception.UnauthorizedException;
import com.splitsmart.api.repository.AppUserRepository;
import com.splitsmart.api.repository.ExpenseGroupRepository;
import com.splitsmart.api.repository.GroupMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GroupService {

    private final ExpenseGroupRepository expenseGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final AppUserRepository appUserRepository;
    private final UserContextService userContextService;
    private final ExpenseService expenseService;
    private final ActivityService activityService;
    private final NotificationService notificationService;

    public GroupService(ExpenseGroupRepository expenseGroupRepository,
                        GroupMemberRepository groupMemberRepository,
                        AppUserRepository appUserRepository,
                        UserContextService userContextService,
                        ExpenseService expenseService,
                        ActivityService activityService,
                        NotificationService notificationService) {
        this.expenseGroupRepository = expenseGroupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.appUserRepository = appUserRepository;
        this.userContextService = userContextService;
        this.expenseService = expenseService;
        this.activityService = activityService;
        this.notificationService = notificationService;
    }

    @Transactional
    public GroupDetailResponse createGroup(CreateGroupRequest request, String email) {
        AppUser owner = userContextService.getRequiredUserByEmail(email);
        ExpenseGroup group = new ExpenseGroup();
        group.setName(request.name().trim());
        group.setDescription(request.description() == null ? null : request.description().trim());
        group.setDefaultCurrency(request.defaultCurrency().trim().toUpperCase(Locale.ROOT));
        group.setInviteCode(generateInviteCode());
        group.setCreatedBy(owner);
        expenseGroupRepository.save(group);

        addMembership(group, owner, GroupRole.OWNER);
        List<AppUser> invitedMembers = resolveUsers(request.memberEmails(), owner.getEmail());
        for (AppUser member : invitedMembers) {
            addMembership(group, member, GroupRole.MEMBER);
            notificationService.createNotification(
                    member,
                    NotificationType.GROUP,
                    "Added to " + group.getName(),
                    owner.getFullName() + " added you to a new group",
                    "/groups/" + group.getId()
            );
        }

        activityService.logEvent(
                group,
                owner,
                ActivityEventType.GROUP_CREATED,
                owner.getFullName() + " created " + group.getName(),
                "Group is ready for expenses and settlements"
        );

        return getGroup(group.getId(), email);
    }

    @Transactional(readOnly = true)
    public List<GroupSummaryResponse> listGroups(String email) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        List<GroupMember> memberships = groupMemberRepository.findByUserId(user.getId());
        return memberships.stream()
                .map(GroupMember::getGroup)
                .distinct()
                .sorted(Comparator.comparing(ExpenseGroup::getUpdatedAt).reversed())
                .map(group -> new GroupSummaryResponse(
                        group.getId(),
                        group.getName(),
                        group.getDescription(),
                        group.getDefaultCurrency(),
                        groupMemberRepository.findByGroupId(group.getId()).size(),
                        expenseService.getUserNetBalanceForGroup(group.getId(), user.getId()),
                        group.getUpdatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public GroupDetailResponse getGroup(Long groupId, String email) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        ExpenseGroup group = getAuthorizedGroup(groupId, user.getId());
        GroupMember currentMembership = groupMemberRepository.findByGroupIdAndUserId(groupId, user.getId())
                .orElseThrow(() -> new UnauthorizedException("You do not have access to this group"));
        List<GroupMemberResponse> members = groupMemberRepository.findByGroupId(groupId).stream()
                .sorted(Comparator.comparing(member -> member.getUser().getFullName()))
                .map(member -> new GroupMemberResponse(
                        member.getUser().getId(),
                        member.getUser().getFullName(),
                        member.getUser().getEmail(),
                        member.getUser().getAvatarColor(),
                        member.getRole().name(),
                        member.getJoinedAt()
                ))
                .toList();
        List<GroupBalanceResponse> balances = expenseService.getPersonalBalancesForGroup(groupId, email);
        List<ExpenseResponse> expenses = expenseService.listGroupExpenses(groupId, email);
        List<SettlementSuggestionResponse> settlementSuggestions = expenseService.getSettlementSuggestions(groupId, email);
        List<ActivityItemResponse> activity = activityService.getGroupActivity(groupId);
        return new GroupDetailResponse(
                group.getId(),
                group.getName(),
                group.getDescription(),
                group.getDefaultCurrency(),
                group.getInviteCode(),
                currentMembership.getRole().name(),
                members,
                balances,
                expenses,
                settlementSuggestions,
                activity
        );
    }

    @Transactional(readOnly = true)
    public GroupInvitePreviewResponse getInvitePreview(String inviteCode, String email) {
        ExpenseGroup group = getGroupByInviteCode(inviteCode);
        AppUser currentUser = email == null || email.isBlank() ? null : userContextService.getRequiredUserByEmail(email);
        boolean alreadyMember = currentUser != null && groupMemberRepository.existsByGroupIdAndUserId(group.getId(), currentUser.getId());
        return new GroupInvitePreviewResponse(
                group.getId(),
                group.getName(),
                group.getDescription(),
                group.getDefaultCurrency(),
                group.getInviteCode(),
                group.getCreatedBy().getFullName(),
                groupMemberRepository.findByGroupId(group.getId()).size(),
                alreadyMember
        );
    }

    @Transactional
    public GroupDetailResponse acceptInvite(String inviteCode, String email) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        ExpenseGroup group = getGroupByInviteCode(inviteCode);
        if (!groupMemberRepository.existsByGroupIdAndUserId(group.getId(), user.getId())) {
            addMembership(group, user, GroupRole.MEMBER);
            activityService.logEvent(
                    group,
                    user,
                    ActivityEventType.MEMBER_ADDED,
                    user.getFullName() + " joined via invite",
                    user.getFullName() + " joined " + group.getName() + " using a shareable invite"
            );
            notificationService.createNotification(
                    group.getCreatedBy(),
                    NotificationType.GROUP,
                    "New member joined " + group.getName(),
                    user.getFullName() + " joined using your invite link",
                    "/groups/" + group.getId()
            );
        }
        return getGroup(group.getId(), email);
    }

    @Transactional
    public GroupDetailResponse addMembers(Long groupId, AddGroupMembersRequest request, String email) {
        AppUser actor = userContextService.getRequiredUserByEmail(email);
        ExpenseGroup group = getAuthorizedGroup(groupId, actor.getId());
        GroupMember actorMembership = groupMemberRepository.findByGroupIdAndUserId(groupId, actor.getId())
                .orElseThrow(() -> new UnauthorizedException("You do not have access to this group"));
        if (actorMembership.getRole() != GroupRole.OWNER) {
            throw new UnauthorizedException("Only group owners can add members");
        }

        Set<Long> existingMemberIds = groupMemberRepository.findByGroupId(groupId).stream()
                .map(member -> member.getUser().getId())
                .collect(Collectors.toSet());
        List<AppUser> users = resolveUsers(request.memberEmails(), null);
        for (AppUser user : users) {
            if (!existingMemberIds.contains(user.getId())) {
                addMembership(group, user, GroupRole.MEMBER);
                activityService.logEvent(
                        group,
                        actor,
                        ActivityEventType.MEMBER_ADDED,
                        actor.getFullName() + " added " + user.getFullName(),
                        user.getFullName() + " joined " + group.getName()
                );
                notificationService.createNotification(
                        user,
                        NotificationType.GROUP,
                        "Added to " + group.getName(),
                        actor.getFullName() + " added you to the group",
                        "/groups/" + group.getId()
                );
            }
        }
        return getGroup(groupId, email);
    }

    @Transactional
    public void removeMember(Long groupId, Long memberId, String email) {
        AppUser actor = userContextService.getRequiredUserByEmail(email);
        ExpenseGroup group = getAuthorizedGroup(groupId, actor.getId());
        GroupMember actorMembership = groupMemberRepository.findByGroupIdAndUserId(groupId, actor.getId())
                .orElseThrow(() -> new UnauthorizedException("You do not have access to this group"));
        if (actorMembership.getRole() != GroupRole.OWNER) {
            throw new UnauthorizedException("Only group owners can remove members");
        }

        GroupMember membership = groupMemberRepository.findByGroupIdAndUserId(groupId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        if (membership.getRole() == GroupRole.OWNER) {
            throw new BadRequestException("The group owner cannot be removed");
        }
        groupMemberRepository.delete(membership);
        activityService.logEvent(
                group,
                actor,
                ActivityEventType.MEMBER_REMOVED,
                actor.getFullName() + " removed " + membership.getUser().getFullName(),
                membership.getUser().getFullName() + " left " + group.getName()
        );
    }

    @Transactional(readOnly = true)
    public List<Long> getUserGroupIds(Long userId) {
        return groupMemberRepository.findByUserId(userId).stream()
                .map(member -> member.getGroup().getId())
                .distinct()
                .toList();
    }

    private ExpenseGroup getAuthorizedGroup(Long groupId, Long userId) {
        ExpenseGroup group = expenseGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        if (!groupMemberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new UnauthorizedException("You do not have access to this group");
        }
        return group;
    }

    private ExpenseGroup getGroupByInviteCode(String inviteCode) {
        return expenseGroupRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new ResourceNotFoundException("Invite not found"));
    }

    private List<AppUser> resolveUsers(List<String> emails, String excludedEmail) {
        if (emails == null || emails.isEmpty()) {
            return List.of();
        }
        Set<String> normalizedEmails = emails.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .filter(value -> excludedEmail == null || !value.equals(excludedEmail.toLowerCase(Locale.ROOT)))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (normalizedEmails.isEmpty()) {
            return List.of();
        }
        List<AppUser> users = appUserRepository.findByEmailIn(normalizedEmails);
        if (users.size() != normalizedEmails.size()) {
            throw new BadRequestException("All directly added members must already have SplitSmart accounts");
        }
        return users;
    }

    private void addMembership(ExpenseGroup group, AppUser user, GroupRole role) {
        GroupMember membership = new GroupMember();
        membership.setGroup(group);
        membership.setUser(user);
        membership.setRole(role);
        membership.setJoinedAt(Instant.now());
        groupMemberRepository.save(membership);
    }

    private String generateInviteCode() {
        String inviteCode;
        do {
            inviteCode = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
        } while (expenseGroupRepository.existsByInviteCode(inviteCode));
        return inviteCode;
    }
}
