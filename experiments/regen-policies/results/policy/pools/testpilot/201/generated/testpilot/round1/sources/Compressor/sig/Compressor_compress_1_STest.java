package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.nio.file.*;
import java.util.zip.GZIPInputStream;

/**
 * Tests {@link Compressor#compress(String, String, String)} for the GZIP case.
 */
public class Compressor_compress_1_STest {

    @Test
    public void testCompress() throws Exception {
        // ----- set‑up temporary files -------------------------------------------------
        Path tempDir = Files.createTempDirectory("compressTest");
        try {
            // original file with known content
            Path original = tempDir.resolve("sample.txt");
            String payload = "The quick brown fox jumps over the lazy dog.";
            Files.write(original, payload.getBytes("UTF-8"));

            // target compressed file (gzip)
            Path compressed = tempDir.resolve("sample.txt.gz");

            // ----- exercise the method -------------------------------------------------
            Compressor compressor = new Compressor();
            // innerEntryName is ignored for gzip, pass null
            compressor.compress(original.toString(), compressed.toString(), null);

            // ----- verify the result ----------------------------------------------------
            assertTrue("Compressed file should exist", Files.exists(compressed));
            assertThat("Compressed file should be non‑empty", Files.size(compressed), greaterThan(0L));

            // Decompress and compare content
            try (InputStream fis = Files.newInputStream(compressed);
                 GZIPInputStream gis = new GZIPInputStream(fis);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[1024];
                int read;
                while ((read = gis.read(buffer)) != -1) {
                    baos.write(buffer, 0, read);
                }
                String decompressed = baos.toString("UTF-8");
                assertThat("Decompressed content must match original", decompressed, equalTo(payload));
            }
        } finally {
            // ----- clean‑up -------------------------------------------------------------
            // Recursively delete the temporary directory
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}
