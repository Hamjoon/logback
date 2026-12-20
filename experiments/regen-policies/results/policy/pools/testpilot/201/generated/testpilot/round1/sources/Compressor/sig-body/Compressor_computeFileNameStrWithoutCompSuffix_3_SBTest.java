package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.Compressor.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_computeFileNameStrWithoutCompSuffix_3_SBTest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ compression – suffix present
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.gz", CompressionMode.GZ));

        // GZ compression – suffix absent
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}", CompressionMode.GZ));

        // ZIP compression – suffix present
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.zip", CompressionMode.ZIP));

        // ZIP compression – suffix absent
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}", CompressionMode.ZIP));

        // XZ compression – suffix present
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.xz", CompressionMode.XZ));

        // XZ compression – suffix absent
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}", CompressionMode.XZ));

        // NONE compression – any pattern should be returned unchanged
        assertEquals("log-%d{yyyy-MM-dd}.gz",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.gz", CompressionMode.NONE));
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}", CompressionMode.NONE));

        // Mismatched suffix – should not be stripped
        assertEquals("log-%d{yyyy-MM-dd}.zip",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.zip", CompressionMode.GZ));
    }
}
