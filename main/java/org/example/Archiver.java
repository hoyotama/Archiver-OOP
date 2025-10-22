package org.example;

import java.io.IOException;
import java.nio.file.Path;

public class Archiver {

    public static void createZip(Path zipPath, Path... sources) throws IOException {
        ZipUtils.createZip(zipPath, sources);
    }

    public static void addToZip(Path zipPath, Path... sources) throws IOException {
        ZipUtils.addToZip(zipPath, sources);
    }

    public static void listZip(Path zipPath) throws IOException {
        ZipUtils.listZip(zipPath);
    }

    public static void extractZip(Path zipPath, Path destDir) throws IOException {
        ZipUtils.extractZip(zipPath, destDir);
    }

    public static void removeFromZip(Path zipPath, String... entries) throws IOException {
        ZipUtils.removeFromZip(zipPath, entries);
    }
}
