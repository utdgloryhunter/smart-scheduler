package com.splitsmart.api.dto.group;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateGroupRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 320) String description,
        @NotBlank String defaultCurrency,
        List<String> memberEmails
) {
}
