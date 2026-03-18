package org.example.crop_d.repository;

import org.example.crop_d.entity.FarmerProfile;
import org.example.crop_d.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Farmer Profile Repository
 * Data access layer for FarmerProfile entity
 */
@Repository
public interface FarmerProfileRepository extends JpaRepository<FarmerProfile, Long> {

    Optional<FarmerProfile> findByUser(User user);

    Optional<FarmerProfile> findByUser_UserId(Long userId);

    List<FarmerProfile> findByAgent(User agent);

    List<FarmerProfile> findByAgent_UserId(Long agentId);

    long countByAgent_UserId(Long agentId);
}
