package com.syncclone.core;

import com.syncclone.enums.OperationType;
import com.syncclone.records.ChangedEntry;
import com.syncclone.records.IndexEntry;
import com.syncclone.records.PendingOperation;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SyncOperationBuilder {
    public static List<PendingOperation> buildPendingOperations(List<IndexEntry> fileIndexNew, List<IndexEntry> fileIndexOld){
        Map<String, IndexEntry> oldMap = fileIndexOld.stream()
                .collect(Collectors.toMap(
                        IndexEntry::relativePath,
                        entry -> entry
                ));
        Map<String, IndexEntry> newMap = fileIndexNew.stream()
                .collect(Collectors.toMap(
                        IndexEntry::relativePath,
                        entry -> entry
                ));


        List<PendingOperation> addedIndexEntries = fileIndexNew.stream()
                .filter(indexEntry -> !oldMap.containsKey(indexEntry.relativePath()))
                .map(entry -> new PendingOperation(entry, OperationType.CREATE))
                .toList();

        List<PendingOperation> removedIndexEntries = fileIndexOld.stream()
                .filter(indexEntry -> !newMap.containsKey(indexEntry.relativePath()))
                .map(entry -> new PendingOperation(entry, OperationType.DELETE))
                .toList();

        List<PendingOperation> changedIndexEntries = fileIndexNew.stream()
                .filter(newEntry -> !newEntry.isDirectory())
                .map(newEntry -> new ChangedEntry(oldMap.get(newEntry.relativePath()), newEntry))
                .filter(pair -> pair.fileIndexOld() != null)
                .filter(pair -> pair.fileIndexOld().hasQuickMetadataChanged(pair.fileIndexNew().size(), pair.fileIndexNew().lastModifiedEpoch()))
                .map(changedEntry -> new PendingOperation(changedEntry.fileIndexNew(), OperationType.UPDATED))
                .toList();

        return Stream.of(removedIndexEntries, addedIndexEntries, changedIndexEntries).flatMap(List::stream).toList();
    }
}
