package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor.CompressionMode;
import org.junit.Test;

/**
 * Tests the {@link Compressor#compress(String, String, String)} method.
 * The test verifies that invoking {@code compress} while the compressor is
 * configured with {@link CompressionMode#NONE} results in an
 * {@link UnsupportedOperationException}, as documented in the source.
 */
public class Compressor_compress_1_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testCompress() {
        // Arrange: create a Compressor and configure it for NONE compression mode.
        Compressor compressor = new Compressor();
        compressor.setCompressionMode(CompressionMode.NONE);

        // Act: call compress – it should immediately throw UnsupportedOperationException.
        // The actual file names are irrelevant because the method should not attempt any I/O.
        compressor.compress("unusedFile.txt", "unusedCompressed.gz", "unusedEntry");
    }
}
