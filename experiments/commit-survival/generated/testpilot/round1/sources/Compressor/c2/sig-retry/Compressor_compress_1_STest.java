package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.Assert.*;

public class Compressor_compress_1_STest {

    @Test
    public void testCompress() throws IOException, RolloverFailure {
        // ----- arrange -------------------------------------------------------
        // create a temporary source file with known content
        File sourceFile = Files.createTempFile("compress-test-src", ".txt").toFile();
        sourceFile.deleteOnExit();
        byte[] originalContent = "Hello Logback Compressor!".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(sourceFile)) {
            fos.write(originalContent);
        }

        // destination zip file (will be created by the compressor)
        File zipFile = Files.createTempFile("compress-test-dst", ".zip").toFile();
        zipFile.deleteOnExit();

        // inner entry name that the compressor should use inside the zip
        String innerEntryName = "inner.txt";

        // ----- act -----------------------------------------------------------
        // Compressor now requires a CompressionMode; we use ZIP.
        Compressor compressor = new Compressor(CompressionMode.ZIP);
        // give it a context so that a StatusManager is available
        compressor.setContext(new ContextBase());

        // The compress method may throw RolloverFailure; let the test fail if it does.
        compressor.compress(sourceFile.getAbsolutePath(),
                            zipFile.getAbsolutePath(),
                            innerEntryName);

        // ----- assert ---------------------------------------------------------
        // 1. The zip file must exist and be non‑empty
        assertTrue("Compressed zip file should exist", zipFile.exists());
        assertTrue("Compressed zip file should not be empty", zipFile.length() > 0);

        // 2. The zip must contain exactly one entry with the expected name
        try (ZipFile zf = new ZipFile(zipFile)) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            assertTrue("Zip should contain at least one entry", entries.hasMoreElements());
            ZipEntry entry = entries.nextElement();
            assertEquals("Inner entry name must match", innerEntryName, entry.getName());
            assertFalse("Zip should contain only one entry", entries.hasMoreElements());

            // 3. The entry's content must be identical to the original file's content
            byte[] zippedContent = zf.getInputStream(entry).readAllBytes();
            assertArrayEquals("Content inside zip must match original", originalContent, zippedContent);
        }

        // 4. No error status should have been added to the compressor's status manager
        boolean hasErrorStatus = compressor.getStatusManager()
                                           .getCopyOfStatusList()
                                           .stream()
                                           .anyMatch(s -> s instanceof ErrorStatus);
        assertFalse("Compressor should not have recorded an ErrorStatus", hasErrorStatus);
    }
}
