package com.syncclone.records;

import java.util.List;

public record ChangedEntry(
        IndexEntry fileIndexOld,
        IndexEntry fileIndexNew
) {
}
