package com.splitsmart.api.dto.group;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AddGroupMembersRequest(
        @NotEmpty List<String> memberEmails
) {
}
