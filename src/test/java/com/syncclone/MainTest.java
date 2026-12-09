package com.syncclone;

import com.syncclone.files.FileTreeService;
import com.syncclone.records.IndexEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @TempDir
    Path tempDir;

    @Test
    void listsImmediateChildrenInSortedOrder() throws IOException {
        Files.writeString(tempDir.resolve("z-file.txt"), "last");
        Files.createDirectory(tempDir.resolve("a-directory"));
        Files.writeString(tempDir.resolve("b-file.txt"), "middle");

        List<String> result = FileTreeService.listDirectoryContentInStrings(tempDir);

        assertEquals(List.of("a-directory", "b-file.txt", "z-file.txt"), result);
    }

    @Test
    void recursivelyIndexesNestedFilesAndDirectories() throws IOException {
        Path nestedDirectory = Files.createDirectory(tempDir.resolve("docs"));
        Files.writeString(nestedDirectory.resolve("readme.md"), "hello");

        Map<String, IndexEntry> entriesByPath = FileTreeService.readRecursively(tempDir).stream()
                .collect(Collectors.toMap(IndexEntry::relativePath, Function.identity()));

        assertTrue(entriesByPath.get("docs").isDirectory());
        assertEquals(5, entriesByPath.get("docs/readme.md").size());
        assertFalse(entriesByPath.get("docs/readme.md").isDirectory());
        assertEquals("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
                entriesByPath.get("docs/readme.md").sha256Hash());
    }
}