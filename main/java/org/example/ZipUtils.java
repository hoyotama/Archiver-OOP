package org.example;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

class ZipUtils {

    static void createZip(Path zipPath, Path... sources) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            for (Path src : sources) {
                if (Files.isDirectory(src)) {
                    Files.walk(src)
                            .filter(Files::isRegularFile)
                            .forEach(f -> {
                                try { addFile(zos, f, src); } catch(IOException e) { e.printStackTrace(); }
                            });
                } else {
                    addFile(zos, src, src.getParent() != null ? src.getParent() : src);
                }
            }
        }
    }

    static void addToZip(Path zipPath, Path... sources) throws IOException {
        // Для простоты: создаём новый zip с теми же файлами
        createZip(zipPath, sources);
    }

    static void listZip(Path zipPath) throws IOException {
        try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            System.out.println("Contents of " + zipPath + ":");
            while(entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                System.out.println(entry.getName() + "  " + entry.getSize());
            }
        }
    }

    static void extractZip(Path zipPath, Path destDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipPath))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.getName() == null || entry.getName().isEmpty()) continue; // пропускаем пустые
                Path outPath = destDir.resolve(entry.getName());
                if (entry.isDirectory()) {
                    Files.createDirectories(outPath);
                } else {
                    Files.createDirectories(outPath.getParent());
                    Files.copy(zis, outPath, StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }
    }

    static void removeFromZip(Path zipPath, String... entriesToRemove) throws IOException {
        Path tempZip = Files.createTempFile("tempZip", ".zip");
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipPath));
             ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(tempZip))) {

            Set<String> removeSet = new HashSet<>(Arrays.asList(entriesToRemove));
            ZipEntry entry;
            byte[] buffer = new byte[1024];
            while ((entry = zis.getNextEntry()) != null) {
                if (!removeSet.contains(entry.getName())) {
                    zos.putNextEntry(new ZipEntry(entry.getName()));
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                    zos.closeEntry();
                }
                zis.closeEntry();
            }
        }
        Files.copy(tempZip, zipPath, StandardCopyOption.REPLACE_EXISTING);
        Files.delete(tempZip);
    }

    private static void addFile(ZipOutputStream zos, Path file, Path base) throws IOException {
        if (base == null) base = file.getParent();
        if (base == null) base = file.getFileSystem().getPath(""); // fallback

        String entryName = base.relativize(file).toString().replace("\\", "/");
        if (entryName.isEmpty()) entryName = file.getFileName().toString();

        zos.putNextEntry(new ZipEntry(entryName));
        Files.copy(file, zos);
        zos.closeEntry();
    }
}
