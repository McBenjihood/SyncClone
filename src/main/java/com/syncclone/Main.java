package com.syncclone;

import com.syncclone.core.SyncInitializer;
import com.syncclone.model.ProjectManifest;

import java.nio.file.Path;

public class Main {
    static final Path sourcePath = Path.of("/home/benji/Obsidian/benjis-vault/BBZW/");
    static final Path configManifestPath = Path.of(System.getProperty("user.home"), ".syncclone", "manifest.json");

    public static void main(String[] args) {
        ProjectManifest projectManifest = SyncInitializer.initializeConfigStructure(sourcePath, configManifestPath);
    }
}
