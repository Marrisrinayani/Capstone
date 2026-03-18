package org.example.crop_d.repository;

import org.example.crop_d.entity.AgentProfile;
import org.example.crop_d.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Agent Profile Repository
 * Data access layer for AgentProfile entity
 */
@Repository
public interface AgentProfileRepository extends JpaRepository<AgentProfile, Long> {
    
    Optional<AgentProfile> findByUser(User user);
    
    Optional<AgentProfile> findByUser_UserId(Long userId);
}
