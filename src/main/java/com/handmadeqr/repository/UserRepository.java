package com.handmadeqr.repository;

import com.handmadeqr.entity.User;
import com.handmadeqr.entity.UserStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    long countByStatus(UserStatus status);

    Page<User> findByStatus(UserStatus status, Pageable pageable);

    Page<User> findByEmailContainingIgnoreCaseOrNicknameContainingIgnoreCase(
            String emailKeyword,
            String nicknameKeyword,
            Pageable pageable
    );

    Page<User> findByStatusAndEmailContainingIgnoreCaseOrStatusAndNicknameContainingIgnoreCase(
            UserStatus emailStatus,
            String emailKeyword,
            UserStatus nicknameStatus,
            String nicknameKeyword,
            Pageable pageable
    );
}
