package com.cohobby.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

/** A link to portfolio media on an external host. Only the URL is stored. */
@Entity
@Table(name = "profile_media_url")
public class ProfileMediaUrl {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id")
    private Profile profile;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private int position;

    protected ProfileMediaUrl() {
    }

    ProfileMediaUrl(Profile profile, String url, int position) {
        this.profile = profile;
        this.url = url;
        this.position = position;
    }

    public String getUrl() {
        return url;
    }

    public int getPosition() {
        return position;
    }
}
