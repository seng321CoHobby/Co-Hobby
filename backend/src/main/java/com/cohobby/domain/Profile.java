package com.cohobby.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** A hobbyist profile (FR-1.2). Each user has at most one. */
@Entity
@Table(name = "profile")
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    private String bio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private TagCategory category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_role_id")
    private SkillRole skillRole;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<ProfileMediaUrl> mediaUrls = new ArrayList<>();

    protected Profile() {
    }

    /** The primary category is the one the skill role belongs to. */
    public Profile(UUID userId, String displayName, String bio, SkillRole skillRole) {
        this.userId = userId;
        this.displayName = displayName;
        this.bio = bio;
        this.category = skillRole.getCategory();
        this.skillRole = skillRole;
    }

    /** Adds a link at the end of the list. */
    public void addMediaUrl(String url) {
        mediaUrls.add(new ProfileMediaUrl(this, url, mediaUrls.size()));
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBio() {
        return bio;
    }

    public TagCategory getCategory() {
        return category;
    }

    public SkillRole getSkillRole() {
        return skillRole;
    }

    public List<ProfileMediaUrl> getMediaUrls() {
        return Collections.unmodifiableList(mediaUrls);
    }
}
