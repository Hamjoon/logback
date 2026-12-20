package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Tests the {@link Compressor#compress(String, String, String)} method.
 */
public class Compressor_compress_1_SDTest {

    @Test
    public void testCompress() throws Exception {
        // ----- set‑up temporary files -------------------------------------------------
        Path tempDir = Files.createTempDirectory("compressTest");
        Path sourceFile = tempDir.resolve("test.txt");
        Path compressedFile = tempDir.resolve("test.zip");
        String innerEntryName = "inner.txt";

        // write known content to the source file
        byte[] originalContent = "Hello Logback Compressor!".getBytes("UTF-8");
        Files.write(sourceFile, originalContent);

        // ----- exercise the method under test -----------------------------------------
        // Compressor now requires a CompressionMode; we use ZIP because we are creating a .zip file
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        // the method may throw RolloverFailure; let the test fail if it does
        compressor.compress(sourceFile.toString(),
                            compressedFile.toString(),
                            innerEntryName);

        // ----- verify the compressed file exists ---------------------------------------
        assertTrue("Compressed file should exist", Files.isRegularFile(compressedFile));

        // ----- verify the zip entry and its content ------------------------------------
        try (ZipFile zip = new ZipFile(compressedFile.toFile())) {
            ZipEntry entry = zip.getEntry(innerEntryName);
            assertNotNull("Zip should contain the inner entry", entry);

            try (InputStream is = zip.getInputStream(entry)) {
                byte[] extracted = is.readAllBytes();
                assertArrayEquals("Extracted content must match original", originalContent, extracted);
            }

            // ensure there is exactly one entry (the one we added)
            int entryCount = 0;
            Enumeration<? extends ZipEntry> e = zip.entries();
            while (e.hasMoreElements()) {
                e.nextElement();
                entryCount++;
            }
            assertEquals("Zip should contain exactly one entry", 1, entryCount);
        } finally {
            // ----- clean‑up ----------------------------------------------------------------
            // delete files and directory; ignore failures – they are not relevant for the test outcome
            try { Files.deleteIfExists(sourceFile); } catch (IOException ignored) {}
            try { Files.deleteIfExists(compressedFile); } catch (IOException ignored) {}
            try { Files.deleteIfExists(tempDir); } catch (IOException ignored) {}
        }
    }
}
