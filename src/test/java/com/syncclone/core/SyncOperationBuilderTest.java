package com.syncclone.core;

import com.syncclone.enums.OperationType;
import com.syncclone.records.IndexEntry;
import com.syncclone.records.PendingOperation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SyncOperationBuilderTest {

    @Test
    void buildsOperationsForAddedRemovedUpdatedAndUnchangedFiles() {
        IndexEntry unchanged = new IndexEntry("unchanged.txt", 4, 100, "same-hash", false);
        IndexEntry updatedBefore = new IndexEntry("updated.txt", 3, 100, "old-hash", false);
        IndexEntry removed = new IndexEntry("removed.txt", 2, 100, "removed-hash", false);

        IndexEntry unchangedNow = new IndexEntry("unchanged.txt", 4, 100, "same-hash", false);
        IndexEntry updatedNow = new IndexEntry("updated.txt", 5, 200, "new-hash", false);
        IndexEntry added = new IndexEntry("added.txt", 1, 100, "added-hash", false);

        List<PendingOperation> operations = SyncOperationBuilder.buildPendingOperations(
                List.of(unchangedNow, updatedNow, added),
                List.of(unchanged, updatedBefore, removed)
        );

        Map<String, OperationType> operationTypesByPath = operations.stream()
                .collect(Collectors.toMap(
                        operation -> operation.indexEntry().relativePath(),
                        PendingOperation::operationType
                ));

        assertEquals(Map.of(
                "added.txt", OperationType.CREATE,
                "removed.txt", OperationType.DELETE,
                "updated.txt", OperationType.UPDATED
        ), operationTypesByPath);
    }
}