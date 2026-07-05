package com.retirementtrust.repository;

import com.retirementtrust.model.Profile;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByUser(User user);
}
