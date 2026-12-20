package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_toString_6_SBTest {

    @Test
    public void testToString() {
        // Create an anonymous concrete subclass of the abstract Compressor,
        // providing a valid CompressionMode required by the superclass constructor.
        Compressor compressor = new Compressor(CompressionMode.GZIP) {
            @Override
            public void compress(String srcFile, String targetFile) throws RolloverFailure {
                // No‑op implementation for testing purposes
            }
        };

        // The toString implementation should return the runtime class name
        String expected = compressor.getClass().getName();
        String actual = compressor.toString();

        assertEquals("Compressor.toString() should return the fully qualified class name",
                     expected, actual);
    }
}
