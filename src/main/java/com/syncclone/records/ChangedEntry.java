package com.syncclone.records;

public record ChangedEntry(
        IndexEntry fileIndexOld,
        IndexEntry fileIndexNew
) {
}
