package com.tasktrack.repository;

import com.tasktrack.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT COALESCE(SUM(te.duration), 0) FROM TimeEntry te WHERE te.user.id = :userId AND te.duration IS NOT NULL")
    Integer sumDurationByUserId(Long userId);
}
