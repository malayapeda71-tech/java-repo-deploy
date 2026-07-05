package com.retirementtrust.repository;

import com.retirementtrust.model.Role;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);

    long countByRole(Role role);

    long countByRoleAndEnabled(Role role, boolean enabled);
}
