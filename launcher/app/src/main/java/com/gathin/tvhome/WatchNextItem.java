package com.gathin.tvhome;

// From addons/continue-watching by @kanishk-sachdeva (MIT).

/** Immutable row from the system Watch Next provider. */
public final class WatchNextItem {
    /** From an app's suggestions, not something half watched. */
    boolean suggested;
    /** The app calls it a clip, a channel or music, so no film or series. */
    boolean clip;
    public final long rowId;
    public final String title;
    public final String episodeTitle;
    public final String packageName;
    public final String applicationLabel;
    public final String intentUri;
    public final String pictureUri;
    public final long lastEngagementTimeUtcMillis;
    public final long lastPlaybackPositionMillis;
    public final long durationMillis;
    public final int watchNextType;
    private final long seasonNumber;
    private final long episodeNumber;

    public WatchNextItem(long rowId, String title, String episodeTitle,
            String packageName, String applicationLabel, String intentUri,
            String pictureUri,
            long lastEngagementTimeUtcMillis, long lastPlaybackPositionMillis,
            long durationMillis, int watchNextType) {
        this(rowId, title, episodeTitle, packageName, applicationLabel, intentUri,
                pictureUri, lastEngagementTimeUtcMillis,
                lastPlaybackPositionMillis, durationMillis, watchNextType, 0, 0);
    }

    WatchNextItem(long rowId, String title, String episodeTitle,
            String packageName, String applicationLabel, String intentUri,
            String pictureUri,
            long lastEngagementTimeUtcMillis, long lastPlaybackPositionMillis,
            long durationMillis, int watchNextType, long seasonNumber, long episodeNumber) {
        this.rowId = rowId;
        this.title = title;
        this.episodeTitle = episodeTitle;
        this.packageName = packageName;
        this.applicationLabel = applicationLabel;
        this.intentUri = intentUri;
        this.pictureUri = pictureUri;
        this.lastEngagementTimeUtcMillis = lastEngagementTimeUtcMillis;
        this.lastPlaybackPositionMillis = lastPlaybackPositionMillis;
        this.durationMillis = durationMillis;
        this.watchNextType = watchNextType;
        this.seasonNumber = seasonNumber;
        this.episodeNumber = episodeNumber;
    }

    public boolean isInProgress() {
        if (lastPlaybackPositionMillis < 0) return false;
        if (durationMillis > 0 && lastPlaybackPositionMillis >= durationMillis) return false;
        if (durationMillis > 0 && lastPlaybackPositionMillis > 0) return true;
        return watchNextType == android.media.tv.TvContract.WatchNextPrograms.WATCH_NEXT_TYPE_CONTINUE;
    }

    public String displayTitle() {
        String base = title == null ? "" : title;
        if (episodeTitle != null && !episodeTitle.trim().isEmpty()) return base + " · " + episodeTitle.trim();
        if (seasonNumber > 0 && episodeNumber > 0) return base + " · S" + seasonNumber + " E" + episodeNumber;
        return base;
    }
}
