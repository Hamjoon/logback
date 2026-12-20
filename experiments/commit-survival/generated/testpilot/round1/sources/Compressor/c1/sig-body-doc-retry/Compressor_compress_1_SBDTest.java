package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.CompressionMode;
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

        // Compressor expects the mode in its constructor
        Compressor gzCompressor = new Compressor(CompressionMode.GZ);
        // compress (innerEntryName is ignored for GZ)
        gzCompressor.compress(source.toString(), gzTarget.toString(), null);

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

        // ---------- NONE compression ----------
        // In Logback, NONE means “no compression”, i.e. a straight copy.
        Path noneTarget = Files.createTempFile("compress-test-none", ".out");
        Compressor noneCompressor = new Compressor(CompressionMode.NONE);
        noneCompressor.compress(source.toString(), noneTarget.toString(), null);

        // verify the file was copied correctly
        assertTrue("NONE target file should exist", Files.exists(noneTarget));
        byte[] copiedBytes = Files.readAllBytes(noneTarget);
        assertArrayEquals("Content of NONE target must match original", originalContent.getBytes("UTF-8"), copiedBytes);

        // cleanup temporary files
        Files.deleteIfExists(source);
        Files.deleteIfExists(gzTarget);
        Files.deleteIfExists(noneTarget);
    }
}
