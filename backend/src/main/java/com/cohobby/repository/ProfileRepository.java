package com.cohobby.repository;

import com.cohobby.domain.Profile;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {

    boolean existsByUserId(UUID userId);
}
