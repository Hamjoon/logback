package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;

public class Compressor_compress_1_SDTest {

    @Test
    public void testCompress() throws Exception {
        // ----- set up a temporary directory and files -----
        Path tempDir = Files.createTempDirectory("compressTest");
        try {
            // original file with known content
            Path originalFile = tempDir.resolve("original.txt");
            byte[] originalContent = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(originalFile, originalContent);

            // target compressed file (ZIP) and inner entry name
            Path compressedFile = tempDir.resolve("compressed.zip");
            String innerEntryName = "inner.txt";

            // ----- invoke the method under test -----
            // Compressor now requires a CompressionMode; we want ZIP compression.
            Compressor compressor = new Compressor(CompressionMode.ZIP);
            compressor.compress(originalFile.toString(),
                                compressedFile.toString(),
                                innerEntryName);

            // ----- verify the compressed file exists -----
            assertTrue("Compressed file should exist", Files.isRegularFile(compressedFile));

            // ----- verify the ZIP contains the expected entry with correct data -----
            try (ZipFile zipFile = new ZipFile(compressedFile.toFile())) {
                ZipEntry entry = zipFile.getEntry(innerEntryName);
                assertNotNull("ZIP should contain entry '" + innerEntryName + "'", entry);
                try (InputStream is = zipFile.getInputStream(entry)) {
                    byte[] extracted = readAllBytes(is);
                    assertArrayEquals("Extracted content must match original", originalContent, extracted);
                }
            }
        } finally {
            // clean up the temporary directory recursively
            deleteRecursively(tempDir);
        }
    }

    // Helper to read all bytes from an InputStream (Java 8 compatible)
    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] tmp = new byte[4096];
        int read;
        while ((read = is.read(tmp)) != -1) {
            buffer.write(tmp, 0, read);
        }
        return buffer.toByteArray();
    }

    // Helper to delete a directory tree
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walk(path)
                .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException e) {
                        // ignore cleanup failures in test
                    }
                });
    }
}
