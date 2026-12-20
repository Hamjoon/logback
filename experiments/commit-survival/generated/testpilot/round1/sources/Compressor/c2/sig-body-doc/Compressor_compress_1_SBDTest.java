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
import org.mockito.Mockito;

import java.io.*;
import java.nio.file.*;
import java.util.zip.GZIPInputStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link Compressor#compress(String, String, String)} method.
 * The test covers the GZ compression mode and verifies that an
 * {@code UnsupportedOperationException} is thrown when the compressor
 * is in {@code NONE} mode.
 */
public class Compressor_compress_1_SBDTest {

    @Test
    public void testCompress() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a temporary source file with known content.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("compressTest");
        tempDir.toFile().deleteOnExit();

        Path sourceFile = tempDir.resolve("source.txt");
        String originalContent = "The quick brown fox jumps over the lazy dog.";
        Files.write(sourceFile, originalContent.getBytes("UTF-8"));
        sourceFile.toFile().deleteOnExit();

        // Destination file for GZ compression
        Path gzFile = tempDir.resolve("source.txt.gz");
        gzFile.toFile().deleteOnExit();

        // -----------------------------------------------------------------
        // 2. Create a Compressor instance and force it into GZ mode.
        // -----------------------------------------------------------------
        Compressor compressor = new Compressor();

        // The enum type is an inner enum of Compressor (CompressionMode).
        // Use reflection to set the private field 'compressionMode'.
        Class<?> compressorClass = compressor.getClass();
        Field modeField = compressorClass.getDeclaredField("compressionMode");
        modeField.setAccessible(true);

        // Obtain the enum constant Compressor.CompressionMode.GZ
        Class<?> modeEnum = modeField.getType(); // should be Compressor$CompressionMode
        Object gzMode = Enum.valueOf((Class<Enum>) modeEnum, "GZ");
        modeField.set(compressor, gzMode);

        // -----------------------------------------------------------------
        // 3. Invoke compress() in GZ mode.
        // -----------------------------------------------------------------
        compressor.compress(sourceFile.toString(), gzFile.toString(), null);

        // Verify that the compressed file exists.
        assertTrue("Compressed .gz file should exist", Files.exists(gzFile));

        // Decompress the .gz file and compare its content with the original.
        try (InputStream fis = Files.newInputStream(gzFile);
             GZIPInputStream gis = new GZIPInputStream(fis);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            String decompressed = new String(baos.toByteArray(), "UTF-8");
            assertEquals("Decompressed content must match original", originalContent, decompressed);
        }

        // -----------------------------------------------------------------
        // 4. Verify that compress() throws when the mode is NONE.
        // -----------------------------------------------------------------
        Object noneMode = Enum.valueOf((Class<Enum>) modeEnum, "NONE");
        modeField.set(compressor, noneMode);

        try {
            compressor.compress(sourceFile.toString(),
                                tempDir.resolve("shouldNotExist.gz").toString(),
                                null);
            fail("Expected UnsupportedOperationException when compression mode is NONE");
        } catch (UnsupportedOperationException e) {
            // Expected exception – test passes.
        }
    }
}
