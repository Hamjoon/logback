package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.Assert.*;

public class Compressor_compress_1_STest {

    @Test
    public void testCompress() throws Exception {
        // ----- set‑up a temporary directory -----
        Path tempDir = Files.createTempDirectory("compressTest");
        tempDir.toFile().deleteOnExit();

        // ----- create a source file with known content -----
        Path sourceFile = tempDir.resolve("source.txt");
        String originalContent = "The quick brown fox jumps over the lazy dog.";
        Files.write(sourceFile, originalContent.getBytes("UTF-8"));
        sourceFile.toFile().deleteOnExit();

        // ----- define the target compressed file -----
        Path compressedFile = tempDir.resolve("archive.zip");
        compressedFile.toFile().deleteOnExit();

        // ----- create a Compressor instance (ZIP mode) -----
        Compressor compressor = new Compressor(Compressor.CompressionMode.ZIP);
        // give it a dummy context so that any status messages do not cause NPEs
        compressor.setContext(new ContextAwareBase() {
            @Override
            public void addStatus(ch.qos.logback.core.status.Status status) {
                // no‑op – we are not interested in status handling for this test
            }
        }.getContext());

        // ----- invoke the method under test -----
        compressor.compress(
                sourceFile.toAbsolutePath().toString(),
                compressedFile.toAbsolutePath().toString(),
                "innerEntry.txt");

        // ----- verify that the compressed file exists -----
        assertTrue("Compressed file should exist", Files.exists(compressedFile));

        // ----- verify that the original file has been deleted (compress() deletes it on success) -----
        assertFalse("Original file should be deleted after compression", Files.exists(sourceFile));

        // ----- open the zip and check the entry name and its content -----
        try (ZipFile zip = new ZipFile(compressedFile.toFile())) {
            ZipEntry entry = zip.getEntry("innerEntry.txt");
            assertNotNull("Zip should contain an entry named 'innerEntry.txt'", entry);

            try (InputStream is = zip.getInputStream(entry);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[1024];
                int read;
                while ((read = is.read(buffer)) != -1) {
                    baos.write(buffer, 0, read);
                }
                String extractedContent = baos.toString("UTF-8");
                assertEquals("Content of the compressed entry must match the original",
                        originalContent, extractedContent);
            }

            // Ensure there are no unexpected extra entries
            Enumeration<? extends ZipEntry> entries = zip.entries();
            int count = 0;
            while (entries.hasMoreElements()) {
                entries.nextElement();
                count++;
            }
            assertEquals("Zip should contain exactly one entry", 1, count);
        }
    }
}
