package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_computeFileNameStrWithoutCompSuffix_4_SBTest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ mode
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", Compressor.CompressionMode.GZ));
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile", Compressor.CompressionMode.GZ));
        // ZIP mode
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile.zip", Compressor.CompressionMode.ZIP));
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile", Compressor.CompressionMode.ZIP));
        // NONE mode (should return the original string unchanged)
        assertEquals("logfile", Compressor.computeFileNameStrWithoutCompSuffix("logfile", Compressor.CompressionMode.NONE));
        assertEquals("logfile.gz", Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", Compressor.CompressionMode.NONE));
        // Cross‑mode checks – suffix not matching the mode should be left untouched
        assertEquals("logfile.gz", Compressor.computeFileNameStrWithoutCompSuffix("logfile.gz", Compressor.CompressionMode.ZIP));
        assertEquals("logfile.zip", Compressor.computeFileNameStrWithoutCompSuffix("logfile.zip", Compressor.CompressionMode.GZ));
    }
}
