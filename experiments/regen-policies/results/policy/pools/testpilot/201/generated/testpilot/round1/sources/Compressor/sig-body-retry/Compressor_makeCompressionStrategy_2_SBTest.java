package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_makeCompressionStrategy_2_SBTest {

    @Test
    public void testMakeCompressionStrategy() {
        // GZ compression should return a GZ compression strategy instance
        Compressor.CompressionStrategy gzStrategy = Compressor.makeCompressionStrategy(CompressionMode.GZ);
        assertNotNull("GZ strategy should not be null", gzStrategy);
        assertTrue("GZ strategy should be a GZ implementation",
                gzStrategy.getClass().getSimpleName().toLowerCase().contains("gz"));

        // ZIP compression should return a ZIP compression strategy instance
        Compressor.CompressionStrategy zipStrategy = Compressor.makeCompressionStrategy(CompressionMode.ZIP);
        assertNotNull("ZIP strategy should not be null", zipStrategy);
        assertTrue("ZIP strategy should be a ZIP implementation",
                zipStrategy.getClass().getSimpleName().toLowerCase().contains("zip"));

        // XZ compression uses dynamic instantiation; it may be unavailable on the classpath.
        // Accept either a proper instance or null (when the class cannot be loaded).
        Compressor.CompressionStrategy xzStrategy = Compressor.makeCompressionStrategy(CompressionMode.XZ);
        if (xzStrategy != null) {
            // If the class is present, it should be an XZ implementation.
            assertTrue("XZ strategy should be an XZ compression strategy implementation",
                    xzStrategy.getClass().getSimpleName().toLowerCase().contains("xz"));
        } else {
            // When the XZ implementation is not on the classpath, the method returns null.
            assertNull("XZ strategy should be null when implementation is missing", xzStrategy);
        }

        // NONE compression mode should throw UnsupportedOperationException
        try {
            Compressor.makeCompressionStrategy(CompressionMode.NONE);
            fail("Expected UnsupportedOperationException for NONE compression mode");
        } catch (UnsupportedOperationException e) {
            // Expected exception
        }
    }
}
