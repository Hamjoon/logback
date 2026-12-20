package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

// Import the enum directly (it is defined as a top‑level type in this package)
import ch.qos.logback.core.rolling.helper.CompressionMode;

public class Compressor_computeFileNameStrWithoutCompSuffix_4_SBTest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // ----- GZ mode -------------------------------------------------------
        // When the pattern ends with ".gz" the suffix should be stripped
        assertEquals("logfile",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz",
                        CompressionMode.GZ));

        // When the pattern does NOT end with ".gz" it should be returned unchanged
        assertEquals("logfile.txt",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.txt",
                        CompressionMode.GZ));

        // ----- ZIP mode ------------------------------------------------------
        // When the pattern ends with ".zip" the suffix should be stripped
        assertEquals("archive",
                Compressor.computeFileNameStrWithoutCompSuffix("archive.zip",
                        CompressionMode.ZIP));

        // When the pattern does NOT end with ".zip" it should be returned unchanged
        assertEquals("archive.tar",
                Compressor.computeFileNameStrWithoutCompSuffix("archive.tar",
                        CompressionMode.ZIP));

        // ----- NONE mode -----------------------------------------------------
        // NONE mode must never modify the supplied pattern, regardless of its suffix
        assertEquals("data.gz",
                Compressor.computeFileNameStrWithoutCompSuffix("data.gz",
                        CompressionMode.NONE));
        assertEquals("data.zip",
                Compressor.computeFileNameStrWithoutCompSuffix("data.zip",
                        CompressionMode.NONE));
        assertEquals("plain.txt",
                Compressor.computeFileNameStrWithoutCompSuffix("plain.txt",
                        CompressionMode.NONE));

        // ----- Null compression mode -----------------------------------------
        // The implementation switches on the enum, so a null argument should
        // result in a NullPointerException (the method is not expected to handle null).
        try {
            Compressor.computeFileNameStrWithoutCompSuffix("file.gz", null);
            fail("Expected NullPointerException when compressionMode is null");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
