package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;

import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.Assert.*;

public class Compressor_compress_1_STest {

    @Test
    public void testCompress() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will be automatically cleaned up
        Path tempDir = Files.createTempDirectory("compressTest");
        try {
            // original file to be compressed
            Path originalFile = tempDir.resolve("original.txt");
            String originalContent = "The quick brown fox jumps over the lazy dog.";
            Files.write(originalFile, originalContent.getBytes("UTF-8"));

            // target compressed file (zip)
            Path zipFile = tempDir.resolve("archive.zip");

            // the entry name that should appear inside the zip
            String innerEntryName = "inner.txt";

            // instantiate the class under test – the Compressor requires a
            // CompressionMode; for a zip archive we use CompressionMode.ZIP
            Compressor compressor = new Compressor(CompressionMode.ZIP);

            // ----- act -----------------------------------------------------------
            compressor.compress(
                    originalFile.toAbsolutePath().toString(),
                    zipFile.toAbsolutePath().toString(),
                    innerEntryName);

            // ----- assert --------------------------------------------------------
            // 1. the original file must have been removed after successful compression
            assertFalse("Original file should be deleted after compression",
                    Files.exists(originalFile));

            // 2. the zip file must exist
            assertTrue("Compressed zip file must exist", Files.exists(zipFile));

            // 3. the zip must contain exactly one entry with the expected name
            try (ZipFile zf = new ZipFile(zipFile.toFile())) {
                Enumeration<? extends ZipEntry> entries = zf.entries();
                assertTrue("Zip should contain at least one entry", entries.hasMoreElements());

                ZipEntry entry = entries.nextElement();
                assertEquals("Entry name must match the supplied innerEntryName",
                        innerEntryName, entry.getName());

                // there must be no additional entries
                assertFalse("Zip should contain only one entry", entries.hasMoreElements());

                // 4. the content of the entry must be identical to the original content
                try (InputStream is = zf.getInputStream(entry)) {
                    byte[] readBytes = readAllBytes(is);
                    String readContent = new String(readBytes, "UTF-8");
                    assertEquals("Content of the compressed entry must match original",
                            originalContent, readContent);
                }
            }
        } finally {
            // clean up the temporary directory in case something went wrong
            deleteRecursively(tempDir);
        }
    }

    // Helper method to read an InputStream fully (Java 8 compatible)
    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

    // Recursive delete that works on both files and directories
    private static void deleteRecursively(Path path) throws IOException {
        if (Files.notExists(path)) {
            return;
        }
        Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                    throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc)
                    throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
