package com.cohobby.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Integration test against a real PostgreSQL (Testcontainers): the application starts, Flyway
 * applies V1 and the DD-04 constraints reject invalid data. Skipped when Docker is not available.
 */
@SpringBootTest
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class SchemaMigrationIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private JdbcTemplate jdbc;

    private long music;
    private long drummer;
    private long guitarist;
    private long painter;

    @BeforeEach
    void seedTags() {
        jdbc.update("TRUNCATE tag_category, skill_role, profile, hobby_group, project RESTART IDENTITY CASCADE");
        music = jdbc.queryForObject("INSERT INTO tag_category (name) VALUES ('Music') RETURNING id", Long.class);
        long art = jdbc.queryForObject("INSERT INTO tag_category (name) VALUES ('Art') RETURNING id", Long.class);
        drummer = role(music, "Drummer");
        guitarist = role(music, "Guitarist");
        painter = role(art, "Painter");
    }

    @Test
    void flywayAppliedTheInitialMigration() {
        Integer applied = jdbc.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE version = '1' AND success", Integer.class);
        assertThat(applied).isEqualTo(1);
    }

    @Test
    void userCannotJoinTheSameGroupTwice() {
        UUID group = group();
        UUID user = UUID.randomUUID();
        member(group, user, "OWNER", guitarist);

        assertThatThrownBy(() -> member(group, user, "MEMBER", drummer))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void roleSlotHoldsOnlyOneMember() {
        UUID group = group();
        UUID slot = UUID.randomUUID();
        jdbc.update("INSERT INTO group_role_slot (id, group_id, category_id, skill_role_id) VALUES (?, ?, ?, ?)",
                slot, group, music, drummer);
        UUID first = member(group, UUID.randomUUID(), "MEMBER", drummer);
        UUID second = member(group, UUID.randomUUID(), "MEMBER", drummer);
        jdbc.update("UPDATE group_role_slot SET member_id = ? WHERE id = ?", first, slot);

        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO group_role_slot (id, group_id, category_id, skill_role_id, member_id) VALUES (?, ?, ?, ?, ?)",
                UUID.randomUUID(), group, music, drummer, second))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void memberSkillRoleMustBelongToTheGroupCategory() {
        UUID group = group();

        assertThatThrownBy(() -> member(group, UUID.randomUUID(), "MEMBER", painter))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void onlyCompletedProjectsCanBeShared() {
        UUID group = group();

        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO project (id, group_id, title, progress_stage, is_shared, shared_at) "
                        + "VALUES (?, ?, 'EP', 'WEEK_1', TRUE, now())", UUID.randomUUID(), group))
                .isInstanceOf(DataIntegrityViolationException.class);
        jdbc.update("INSERT INTO project (id, group_id, title, progress_stage, is_shared, shared_at) "
                + "VALUES (?, ?, 'EP', 'COMPLETED', TRUE, now())", UUID.randomUUID(), group);
    }

    private long role(long categoryId, String name) {
        return jdbc.queryForObject("INSERT INTO skill_role (category_id, name) VALUES (?, ?) RETURNING id",
                Long.class, categoryId, name);
    }

    private UUID group() {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO hobby_group (id, name, category_id) VALUES (?, 'Ankara Indie Collective', ?)",
                id, music);
        return id;
    }

    private UUID member(UUID group, UUID user, String memberRole, long skillRole) {
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO group_member (id, group_id, category_id, user_id, member_role, skill_role_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)", id, group, music, user, memberRole, skillRole);
        return id;
    }
}
