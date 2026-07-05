package com.retirementtrust.service;

import com.retirementtrust.dto.ProfileRequest;
import com.retirementtrust.dto.ProfileResponse;
import com.retirementtrust.model.Profile;
import com.retirementtrust.model.User;
import com.retirementtrust.repository.ProfileRepository;
import com.retirementtrust.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Create or update the extended profile for the authenticated user.
 * fullName and email are read from the User entity (managed by Auth), not here.
 */
@Service
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileService(ProfileRepository profileRepository, UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String email) {
        User user = getUser(email);
        Profile profile = profileRepository.findByUser(user)
                .orElse(Profile.builder().user(user).build());
        return toDto(user, profile);
    }

    @Transactional
    public ProfileResponse upsertProfile(String email, ProfileRequest req) {
        User user = getUser(email);
        Profile profile = profileRepository.findByUser(user)
                .orElse(Profile.builder().user(user).build());

        profile.setMobile(req.mobile());
        profile.setMaritalStatus(req.maritalStatus());
        profile.setNumDependents(req.numDependents());
        profile.setNationality(req.nationality());
        profile.setAddressLine1(req.addressLine1());
        profile.setAddressLine2(req.addressLine2());
        profile.setCity(req.city());
        profile.setState(req.state());
        profile.setCountry(req.country());
        profile.setPostalCode(req.postalCode());

        profileRepository.save(profile);
        return toDto(user, profile);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private ProfileResponse toDto(User user, Profile p) {
        return new ProfileResponse(
                p.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                p.getMobile(),
                p.getMaritalStatus(),
                p.getNumDependents(),
                p.getNationality(),
                p.getAddressLine1(),
                p.getAddressLine2(),
                p.getCity(),
                p.getState(),
                p.getCountry(),
                p.getPostalCode()
        );
    }
}
