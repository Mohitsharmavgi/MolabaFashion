package com.suvastra.ecommerce.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByPhone(String phone);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);

    List<User> findByRole_NameAndActiveTrue(String roleName);

    Page<User> findByRole_NameAndActiveTrue(String roleName, Pageable pageable);

    Page<User> findByRole_Name(String roleName, Pageable pageable);

    Page<User> findByFirstNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firstName, String email, Pageable pageable);

    long countByRole_Name(String roleName);
}
