package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class Compressor_toString_4_SBTest {

    @Test
    public void testToString() {
        // Create a minimal concrete subclass of the (abstract) Compressor.
        // The constructor requires a CompressionMode – we can use any valid mode,
        // e.g., CompressionMode.GZIP.
        Compressor compressor = new Compressor(CompressionMode.GZIP) {
            @Override
            public void compress(File src, File dest) throws IOException {
                // No‑op implementation – we only need an instance to test toString().
            }
        };

        // The toString() implementation should return the fully‑qualified class name.
        String expected = compressor.getClass().getName();
        String actual = compressor.toString();

        assertEquals("Compressor.toString() should return the class name", expected, actual);
    }
}
