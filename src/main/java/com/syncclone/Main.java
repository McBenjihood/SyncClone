package com.syncclone;

import com.syncclone.core.SyncOperationBuilder;
import com.syncclone.core.SynccloneInitializer;
import com.syncclone.files.FileTreeService;
import com.syncclone.json.JsonCodec;
import com.syncclone.model.ProjectManifest;
import com.syncclone.records.PendingOperation;
import org.tinylog.Logger;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {
    static final Path sourcePath = Path.of("/home/benji/Obsidian/benjis-vault/BBZW/");
    static final Path configManifestPath = Path.of(System.getProperty("user.home"), ".syncclone", "manifest.json");

    public static void main(String[] args) {
        ProjectManifest projectManifest = SynccloneInitializer.initializeConfigStructure(sourcePath, configManifestPath);
        Logger.info("initialized Syncclone config directory");
    }
}
