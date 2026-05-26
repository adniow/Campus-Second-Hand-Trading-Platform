package org.example.campussecondhandplatform.repository;

import org.example.campussecondhandplatform.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByStudentId(String studentId);

    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.studentId = :account OR u.email = :account")
    Optional<User> findByStudentIdOrEmail(@Param("account") String account);

    boolean existsByStudentId(String studentId);

    boolean existsByEmail(String email);

    @Query("SELECT COUNT(u) FROM User u WHERE u.verificationStatus = 1")
    long countPendingAuthUsers();

    Page<User> findByVerificationStatus(Integer verificationStatus, Pageable pageable);

    Page<User> findByStatus(Integer status, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.studentId LIKE CONCAT('%', :keyword, '%') OR u.nickname LIKE CONCAT('%', :keyword, '%') OR u.email LIKE CONCAT('%', :keyword, '%') OR u.realName LIKE CONCAT('%', :keyword, '%')")
    Page<User> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT u FROM User u WHERE (u.studentId LIKE CONCAT('%', :keyword, '%') OR u.nickname LIKE CONCAT('%', :keyword, '%') OR u.email LIKE CONCAT('%', :keyword, '%') OR u.realName LIKE CONCAT('%', :keyword, '%')) AND u.status = :status")
    Page<User> findByKeywordAndStatus(@Param("keyword") String keyword, @Param("status") Integer status, Pageable pageable);

    Long countByStatus(Integer status);

    Long countByVerificationStatus(Integer verificationStatus);
}