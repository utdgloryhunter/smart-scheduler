package com.splitsmart.api.dto.group;

public record GroupInvitePreviewResponse(
        Long groupId,
        String groupName,
        String groupDescription,
        String defaultCurrency,
        String inviteCode,
        String invitedByName,
        int memberCount,
        boolean alreadyMember
) {
}
