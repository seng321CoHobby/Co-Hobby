package com.cohobby.repository;

import com.cohobby.domain.HobbyGroup;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HobbyGroupRepository extends JpaRepository<HobbyGroup, UUID> {
}
