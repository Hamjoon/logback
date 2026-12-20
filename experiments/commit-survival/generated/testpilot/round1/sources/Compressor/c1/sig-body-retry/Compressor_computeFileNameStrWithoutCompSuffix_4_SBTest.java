package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.rolling.helper.CompressionMode;   // import the enum

public class Compressor_computeFileNameStrWithoutCompSuffix_4_SBTest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ mode
        assertEquals("logfile",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", CompressionMode.GZ));
        assertEquals("logfile",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile", CompressionMode.GZ));

        // ZIP mode
        assertEquals("logfile",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.zip", CompressionMode.ZIP));
        assertEquals("logfile",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile", CompressionMode.ZIP));

        // NONE mode (should return the original string unchanged)
        assertEquals("logfile",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile", CompressionMode.NONE));
        assertEquals("logfile.gz",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", CompressionMode.NONE));

        // Cross‑mode checks – suffix not matching the mode should be left untouched
        assertEquals("logfile.gz",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", CompressionMode.ZIP));
        assertEquals("logfile.zip",
                Compressor.computeFileNameStrWithoutCompSuffix("logfile.zip", CompressionMode.GZ));
    }
}
