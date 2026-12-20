package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.nio.file.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

/**
 * Tests the {@link Compressor#asyncCompress(String, String, String)} method.
 *
 * The test creates a temporary file, asks the compressor to compress it
 * asynchronously and then verifies that:
 * <ul>
 *   <li>a {@link Future} is returned and completes without exception,</li>
 *   <li>the compressed file is created and is non‑empty,</li>
 *   <li>the compressed file can be decompressed back to the original content.</li>
 * </ul>
 *
 * The test runs on JUnit‑4 and uses only the public API of {@link Compressor}.
 */
public class Compressor_asyncCompress_7_STest {

    @Test
    public void testAsyncCompress() throws Exception {
        // -----------------------------------------------------------------
        // 1. Set up a temporary directory and a source file with known content
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("compressor-test-");
        tempDir.toFile().deleteOnExit();

        Path sourceFile = tempDir.resolve("sample.txt");
        String originalContent = "The quick brown fox jumps over the lazy dog.";
        Files.write(sourceFile, originalContent.getBytes("UTF-8"));
        sourceFile.toFile().deleteOnExit();

        // The target compressed file (gzip)
        Path compressedFile = tempDir.resolve("sample.txt.gz");
        compressedFile.toFile().deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Invoke asyncCompress
        // -----------------------------------------------------------------
        // Compressor requires a CompressionMode; we use GZIP for this test.
        Compressor compressor = new Compressor(CompressionMode.GZIP);
        Future<?> future = compressor.asyncCompress(
                sourceFile.toAbsolutePath().toString(),
                compressedFile.toAbsolutePath().toString(),
                null   // innerEntryName is not used for gzip
        );

        // -----------------------------------------------------------------
        // 3. Wait for the asynchronous task to finish
        // -----------------------------------------------------------------
        // The task should finish quickly; we give it a generous timeout.
        future.get(5, TimeUnit.SECONDS);

        // -----------------------------------------------------------------
        // 4. Verify that the compressed file exists and is non‑empty
        // -----------------------------------------------------------------
        assertTrue("Compressed file should exist", Files.exists(compressedFile));
        assertThat("Compressed file should not be empty",
                Files.size(compressedFile), greaterThan(0L));

        // -----------------------------------------------------------------
        // 5. Decompress the file and compare the content with the original
        // -----------------------------------------------------------------
        try (InputStream fis = Files.newInputStream(compressedFile);
             GZIPInputStream gis = new GZIPInputStream(fis);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int n;
            while ((n = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
            String decompressed = baos.toString("UTF-8");
            assertEquals("Decompressed content must match original", originalContent, decompressed);
        }

        // -----------------------------------------------------------------
        // 6. Clean up (handled by deleteOnExit, but we also try immediate delete)
        // -----------------------------------------------------------------
        Files.deleteIfExists(compressedFile);
        Files.deleteIfExists(sourceFile);
        Files.deleteIfExists(tempDir);
    }
}
