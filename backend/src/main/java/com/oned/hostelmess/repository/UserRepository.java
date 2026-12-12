package com.oned.hostelmess.repository;

import com.oned.hostelmess.model.Role;
import com.oned.hostelmess.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    List<User> findByRoleOrderByNameAsc(Role role);

    List<User> findAllByOrderByRoleAscNameAsc();

    long countByRoleAndActiveTrue(Role role);
}
