package com.splitsmart.api.service;

import com.splitsmart.api.entity.AppUser;
import com.splitsmart.api.exception.ResourceNotFoundException;
import com.splitsmart.api.repository.AppUserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserContextService {

    private final AppUserRepository appUserRepository;

    public UserContextService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AppUser getRequiredUserByEmail(String email) {
        return appUserRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public AppUser getRequiredUserById(Long userId) {
        return appUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
