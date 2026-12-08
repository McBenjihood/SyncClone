package com.syncclone.records;

public record IndexEntry(
        String relativePath,
        long size, //Size in Bytes
        long lastModifiedEpoch, // UnixTimestamp in ms
        String sha256Hash,
        boolean isDirectory
) {
    public boolean hasQuickMetadataChanged(long currentSize, long currentModified) {
        return this.size != currentSize || this.lastModifiedEpoch != currentModified;
    }
}
