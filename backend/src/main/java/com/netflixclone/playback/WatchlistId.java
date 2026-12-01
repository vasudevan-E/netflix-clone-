package com.netflixclone.playback;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class WatchlistId implements Serializable {
    @Column(name = "profile_id")
    private Long profileId;

    @Column(name = "title_id")
    private Long titleId;

    public WatchlistId() {}

    public WatchlistId(Long profileId, Long titleId) {
        this.profileId = profileId;
        this.titleId = titleId;
    }

    public Long getProfileId() { return profileId; }
    public Long getTitleId() { return titleId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WatchlistId that)) return false;
        return Objects.equals(profileId, that.profileId) && Objects.equals(titleId, that.titleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(profileId, titleId);
    }
}
