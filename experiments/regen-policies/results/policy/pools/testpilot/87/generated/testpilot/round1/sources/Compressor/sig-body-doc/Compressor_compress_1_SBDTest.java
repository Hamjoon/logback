package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link Compressor#compress(String, String, String)} method.
 * The test covers the GZ compression path and the behaviour when the
 * compressor is configured with {@code NONE} compression mode (an
 * {@link UnsupportedOperationException} must be thrown).
 */
public class Compressor_compress_1_SBDTest {

    @Test
    public void testCompress() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a temporary file to be compressed
        // --------------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("compressTest");
        tempDir.toFile().deleteOnExit();

        Path sourceFile = tempDir.resolve("sample.txt");
        String sampleContent = "Logback test data – this text will be compressed.";
        Files.write(sourceFile, sampleContent.getBytes("UTF-8"));
        sourceFile.toFile().deleteOnExit();

        // --------------------------------------------------------------------
        // 2. Test GZ compression
        // --------------------------------------------------------------------
        Compressor gzCompressor = new Compressor();

        // Force the private compressionMode field to GZ via reflection
        Field modeField = Compressor.class.getDeclaredField("compressionMode");
        modeField.setAccessible(true);
        // The enum type is Compressor.CompressionMode
        Object gzMode = Enum.valueOf(
                (Class<Enum>) Class.forName("ch.qos.logback.core.rolling.helper.Compressor$CompressionMode"),
                "GZ");
        modeField.set(gzCompressor, gzMode);

        // Destination file for the gzipped output
        Path gzFile = tempDir.resolve("sample.txt.gz");
        gzFile.toFile().deleteOnExit();

        // Perform compression
        gzCompressor.compress(sourceFile.toString(), gzFile.toString(), null);

        // Verify that the gz file exists and is non‑empty
        assertTrue("GZ file should exist after compression", Files.exists(gzFile));
        assertTrue("GZ file should not be empty", Files.size(gzFile) > 0);

        // --------------------------------------------------------------------
        // 3. Test behaviour when compression mode is NONE
        // --------------------------------------------------------------------
        Compressor noneCompressor = new Compressor();
        Object noneMode = Enum.valueOf(
                (Class<Enum>) Class.forName("ch.qos.logback.core.rolling.helper.Compressor$CompressionMode"),
                "NONE");
        modeField.set(noneCompressor, noneMode);

        Path dummyDest = tempDir.resolve("dummy.out");
        dummyDest.toFile().deleteOnExit();

        try {
            noneCompressor.compress(sourceFile.toString(), dummyDest.toString(), null);
            fail("compress() should throw UnsupportedOperationException when mode is NONE");
        } catch (UnsupportedOperationException ex) {
            // Expected exception – verify the message contains the expected text
            assertThat(ex.getMessage(),
                    Matchers.containsString("compress method called in NONE compression mode"));
        }

        // --------------------------------------------------------------------
        // 4. Clean up (the deleteOnExit calls already guarantee cleanup,
        //    but we also attempt immediate deletion for good measure)
        // --------------------------------------------------------------------
        Files.deleteIfExists(gzFile);
        Files.deleteIfExists(dummyDest);
        Files.deleteIfExists(sourceFile);
        Files.deleteIfExists(tempDir);
    }
}
