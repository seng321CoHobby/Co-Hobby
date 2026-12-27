package com.cohobby.support;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Test-data builders for profiles, groups and projects, for integration tests on
 * {@link PostgresIntegrationTest}. Every builder has working defaults, so a test sets only what
 * matters to it. Rows are written with SQL, so a test can start from a state that the API reaches
 * only after several calls, such as a COMPLETED project.
 *
 * <pre>
 * TestData data = new TestData(jdbcTemplate);
 * UUID groupId = data.group().owner(OWNER_ID).member(MEMBER_ID, "Drummer").needs("Vocalist").save();
 * UUID projectId = data.project(groupId).stage("COMPLETED").save();
 * ...
 * data.deleteAll(); // in &#64;AfterEach: removes only what this object created
 * </pre>
 */
public final class TestData {

    private final JdbcTemplate jdbc;
    private final List<UUID> profiles = new ArrayList<>();
    private final List<UUID> groups = new ArrayList<>();

    public TestData(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** A Music / Guitarist profile for this user. */
    public ProfileBuilder profile(UUID userId) {
        return new ProfileBuilder(userId);
    }

    /** A Music group whose OWNER is a Guitarist, with no other members and no open roles. */
    public GroupBuilder group() {
        return new GroupBuilder();
    }

    /** A project of this group, in PLANNING and not shared. */
    public ProjectBuilder project(UUID groupId) {
        return new ProjectBuilder(groupId);
    }

    /** A pending join request of this user for a role of a Music group; it is deleted with the group. */
    public UUID joinRequest(UUID groupId, UUID userId, String skillRole) {
        UUID id = UUID.randomUUID();
        long categoryId = categoryId("Music");
        jdbc.update("INSERT INTO join_request (id, group_id, category_id, user_id, skill_role_id)"
                + " VALUES (?, ?, ?, ?, ?)", id, groupId, categoryId, userId, skillRoleId(categoryId, skillRole));
        return id;
    }

    /** Deletes the profiles and groups created here; members, roles and projects go with the group. */
    public void deleteAll() {
        groups.forEach(id -> {
            // A slot points at its member without ON DELETE CASCADE, so the slots go first.
            jdbc.update("DELETE FROM group_role_slot WHERE group_id = ?", id);
            jdbc.update("DELETE FROM hobby_group WHERE id = ?", id);
        });
        profiles.forEach(id -> jdbc.update("DELETE FROM profile WHERE id = ?", id));
        groups.clear();
        profiles.clear();
    }

    private long categoryId(String category) {
        return jdbc.queryForObject("SELECT id FROM tag_category WHERE name = ?", Long.class, category);
    }

    private long skillRoleId(long categoryId, String role) {
        return jdbc.queryForObject(
                "SELECT id FROM skill_role WHERE category_id = ? AND name = ?", Long.class, categoryId, role);
    }

    public final class ProfileBuilder {

        private final UUID userId;
        private String displayName = "Test User";
        private String category = "Music";
        private String skillRole = "Guitarist";

        private ProfileBuilder(UUID userId) {
            this.userId = userId;
        }

        public ProfileBuilder displayName(String displayName) {
            this.displayName = displayName;
            return this;
        }

        public ProfileBuilder skill(String category, String skillRole) {
            this.category = category;
            this.skillRole = skillRole;
            return this;
        }

        public UUID save() {
            UUID id = UUID.randomUUID();
            long categoryId = categoryId(category);
            jdbc.update("INSERT INTO profile (id, user_id, display_name, category_id, skill_role_id)"
                    + " VALUES (?, ?, ?, ?, ?)", id, userId, displayName, categoryId, skillRoleId(categoryId, skillRole));
            profiles.add(id);
            return id;
        }
    }

    public final class GroupBuilder {

        private record Member(UUID userId, String skillRole) {
        }

        private String name = "Test Group";
        private String category = "Music";
        private Member owner = new Member(TestTokens.OWNER_ID, "Guitarist");
        private final List<Member> members = new ArrayList<>();
        private final List<String> openRoles = new ArrayList<>();

        private GroupBuilder() {
        }

        public GroupBuilder name(String name) {
            this.name = name;
            return this;
        }

        /** Sets the category; give the owner a role of it with {@link #owner(UUID, String)}. */
        public GroupBuilder category(String category) {
            this.category = category;
            return this;
        }

        public GroupBuilder owner(UUID userId) {
            return owner(userId, owner.skillRole());
        }

        public GroupBuilder owner(UUID userId, String skillRole) {
            this.owner = new Member(userId, skillRole);
            return this;
        }

        /** Adds a MEMBER who fills the needed role {@code skillRole}. */
        public GroupBuilder member(UUID userId, String skillRole) {
            members.add(new Member(userId, skillRole));
            return this;
        }

        /** Adds needed roles that are still open. */
        public GroupBuilder needs(String... skillRoles) {
            openRoles.addAll(List.of(skillRoles));
            return this;
        }

        public UUID save() {
            UUID id = UUID.randomUUID();
            long categoryId = categoryId(category);
            jdbc.update("INSERT INTO hobby_group (id, name, category_id) VALUES (?, ?, ?)", id, name, categoryId);
            groups.add(id);
            insertMember(id, categoryId, owner, "OWNER");
            members.forEach(member ->
                    insertSlot(id, categoryId, member.skillRole(), insertMember(id, categoryId, member, "MEMBER")));
            openRoles.forEach(role -> insertSlot(id, categoryId, role, null));
            return id;
        }

        private UUID insertMember(UUID groupId, long categoryId, Member member, String memberRole) {
            UUID id = UUID.randomUUID();
            jdbc.update("INSERT INTO group_member (id, group_id, category_id, user_id, member_role, skill_role_id)"
                    + " VALUES (?, ?, ?, ?, ?, ?)", id, groupId, categoryId, member.userId(), memberRole,
                    skillRoleId(categoryId, member.skillRole()));
            return id;
        }

        private void insertSlot(UUID groupId, long categoryId, String skillRole, UUID memberId) {
            jdbc.update("INSERT INTO group_role_slot (id, group_id, category_id, skill_role_id, member_id)"
                    + " VALUES (?, ?, ?, ?, ?)", UUID.randomUUID(), groupId, categoryId,
                    skillRoleId(categoryId, skillRole), memberId);
        }
    }

    public final class ProjectBuilder {

        private final UUID groupId;
        private String title = "Test Project";
        private String stage = "PLANNING";
        private boolean shared;

        private ProjectBuilder(UUID groupId) {
            this.groupId = groupId;
        }

        public ProjectBuilder title(String title) {
            this.title = title;
            return this;
        }

        /** PLANNING, WEEK_1, WEEK_2 or COMPLETED. */
        public ProjectBuilder stage(String stage) {
            this.stage = stage;
            return this;
        }

        /** Shares the project on the public feed; only a COMPLETED project can be shared. */
        public ProjectBuilder shared() {
            this.stage = "COMPLETED";
            this.shared = true;
            return this;
        }

        public UUID save() {
            UUID id = UUID.randomUUID();
            jdbc.update("INSERT INTO project (id, group_id, title, progress_stage, is_shared, shared_at)"
                    + " VALUES (?, ?, ?, ?, ?, CASE WHEN ? THEN now() END)", id, groupId, title, stage, shared, shared);
            return id;
        }
    }
}
