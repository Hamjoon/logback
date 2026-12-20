package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_computeFileNameStrWithoutCompSuffix_3_SBTest {

    @Test
    public void testComputeFileNameStrWithoutCompSuffix() {
        // GZ compression – suffix present
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.gz",
                        Compressor.CompressionMode.GZ));

        // GZ compression – suffix absent
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}",
                        Compressor.CompressionMode.GZ));

        // ZIP compression – suffix present
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.zip",
                        Compressor.CompressionMode.ZIP));

        // ZIP compression – suffix absent
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}",
                        Compressor.CompressionMode.ZIP));

        // XZ compression – suffix present
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.xz",
                        Compressor.CompressionMode.XZ));

        // XZ compression – suffix absent
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}",
                        Compressor.CompressionMode.XZ));

        // NONE compression – any pattern should be returned unchanged
        assertEquals("log-%d{yyyy-MM-dd}.gz",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.gz",
                        Compressor.CompressionMode.NONE));
        assertEquals("log-%d{yyyy-MM-dd}",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}",
                        Compressor.CompressionMode.NONE));

        // Mismatched suffix – should not be stripped
        assertEquals("log-%d{yyyy-MM-dd}.zip",
                Compressor.computeFileNameStrWithoutCompSuffix("log-%d{yyyy-MM-dd}.zip",
                        Compressor.CompressionMode.GZ));
    }
}
