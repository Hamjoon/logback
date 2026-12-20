package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.Assert.*;

public class Compressor_compress_1_SDTest {

    @Test
    public void testCompress() throws Exception {
        // --------------------------------------------------------------------
        // 1) Prepare a temporary source file with known content
        // --------------------------------------------------------------------
        File sourceFile = File.createTempFile("logback-test-src", ".txt");
        sourceFile.deleteOnExit();
        String originalContent = "The quick brown fox jumps over the lazy dog";
        Files.write(sourceFile.toPath(), originalContent.getBytes(StandardCharsets.UTF_8));

        // --------------------------------------------------------------------
        // 2) GZIP compression (innerEntryName is ignored for GZIP)
        // --------------------------------------------------------------------
        File gzipFile = File.createTempFile("logback-test-gz", ".gz");
        gzipFile.deleteOnExit();

        // The method under test – create an instance because compress() is non‑static
        Compressor compressor = new Compressor();
        compressor.compress(sourceFile.getAbsolutePath(),
                            gzipFile.getAbsolutePath(),
                            null); // innerEntryName not needed for GZIP

        assertTrue("GZIP file should have been created", gzipFile.exists());

        // De‑compress and verify the content matches the original
        try (InputStream fis = new FileInputStream(gzipFile);
             GZIPInputStream gis = new GZIPInputStream(fis)) {
            byte[] decompressed = gis.readAllBytes();
            String roundTrip = new String(decompressed, StandardCharsets.UTF_8);
            assertEquals("De‑compressed GZIP content must equal original", originalContent, roundTrip);
        }

        // --------------------------------------------------------------------
        // 3) ZIP compression (innerEntryName is the name of the entry inside the ZIP)
        // --------------------------------------------------------------------
        File zipFile = File.createTempFile("logback-test-zip", ".zip");
        zipFile.deleteOnExit();
        String entryName = "inner.txt";

        // Re‑use the same Compressor instance (or create a new one)
        compressor.compress(sourceFile.getAbsolutePath(),
                            zipFile.getAbsolutePath(),
                            entryName);

        assertTrue("ZIP file should have been created", zipFile.exists());

        // Open the ZIP and verify the entry and its content
        try (ZipFile zf = new ZipFile(zipFile)) {
            ZipEntry entry = zf.getEntry(entryName);
            assertNotNull("ZIP entry '" + entryName + "' must exist", entry);
            try (InputStream is = zf.getInputStream(entry)) {
                byte[] zipContent = is.readAllBytes();
                String zipRoundTrip = new String(zipContent, StandardCharsets.UTF_8);
                assertEquals("Content of ZIP entry must equal original", originalContent, zipRoundTrip);
            }
        }
    }
}
