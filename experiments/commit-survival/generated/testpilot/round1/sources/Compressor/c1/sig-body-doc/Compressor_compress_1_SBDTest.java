package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor.CompressionMode;
import org.junit.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.*;

public class Compressor_compress_1_SBDTest {

    @Test
    public void testCompress() throws Exception {
        // ---------- GZ compression ----------
        // create a temporary source file with known content
        Path source = Files.createTempFile("compress-test-src", ".txt");
        String originalContent = "The quick brown fox jumps over the lazy dog.";
        Files.write(source, originalContent.getBytes("UTF-8"));

        // target compressed file
        Path gzTarget = Files.createTempFile("compress-test-gz", ".gz");

        Compressor compressor = new Compressor();
        compressor.setCompressionMode(CompressionMode.GZ);
        // compress (innerEntryName is ignored for GZ)
        compressor.compress(source.toString(), gzTarget.toString(), null);

        // verify compressed file exists and is not empty
        assertTrue("GZ file should exist", Files.exists(gzTarget));
        assertTrue("GZ file should not be empty", Files.size(gzTarget) > 0);

        // decompress and compare content
        try (InputStream fis = Files.newInputStream(gzTarget);
             GZIPInputStream gis = new GZIPInputStream(fis);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            String decompressed = baos.toString("UTF-8");
            assertEquals("Decompressed content must match original", originalContent, decompressed);
        }

        // ---------- NONE compression (unsupported) ----------
        compressor.setCompressionMode(CompressionMode.NONE);
        Path dummyTarget = Files.createTempFile("compress-test-none", ".out");
        try {
            compressor.compress(source.toString(), dummyTarget.toString(), null);
            fail("compress should throw UnsupportedOperationException when mode is NONE");
        } catch (UnsupportedOperationException e) {
            // expected
        } finally {
            // cleanup temporary files
            Files.deleteIfExists(source);
            Files.deleteIfExists(gzTarget);
            Files.deleteIfExists(dummyTarget);
        }
    }
}
