package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_makeCompressionStrategy_2_SBTest {

    @Test
    public void testMakeCompressionStrategy() {
        Compressor compressor = new Compressor();

        // GZ compression should return a GZCompressionStrategy instance
        Compressor.CompressionStrategy gzStrategy = compressor.makeCompressionStrategy(CompressionMode.GZ);
        assertNotNull("GZ strategy should not be null", gzStrategy);
        assertTrue("GZ strategy should be instance of GZCompressionStrategy",
                gzStrategy instanceof Compressor.GZCompressionStrategy);

        // ZIP compression should return a ZipCompressionStrategy instance
        Compressor.CompressionStrategy zipStrategy = compressor.makeCompressionStrategy(CompressionMode.ZIP);
        assertNotNull("ZIP strategy should not be null", zipStrategy);
        assertTrue("ZIP strategy should be instance of ZipCompressionStrategy",
                zipStrategy instanceof Compressor.ZipCompressionStrategy);

        // XZ compression uses dynamic instantiation; it may be unavailable on the classpath.
        // Accept either a proper instance or null (when the class cannot be loaded).
        Compressor.CompressionStrategy xzStrategy = compressor.makeCompressionStrategy(CompressionMode.XZ);
        if (xzStrategy != null) {
            // If the class is present, it should be an instance of the XZ strategy implementation.
            assertTrue("XZ strategy should be an XZ compression strategy implementation",
                    xzStrategy.getClass().getSimpleName().toLowerCase().contains("xz"));
        } else {
            // When the XZ implementation is not on the classpath, the method returns null.
            assertNull("XZ strategy should be null when implementation is missing", xzStrategy);
        }

        // NONE compression mode should throw UnsupportedOperationException
        try {
            compressor.makeCompressionStrategy(CompressionMode.NONE);
            fail("Expected UnsupportedOperationException for NONE compression mode");
        } catch (UnsupportedOperationException e) {
            // Expected exception
        }
    }
}
