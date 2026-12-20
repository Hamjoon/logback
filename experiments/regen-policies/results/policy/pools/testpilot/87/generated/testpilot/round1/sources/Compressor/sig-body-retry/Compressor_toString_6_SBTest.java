package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.GZIPCompression;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_toString_6_SBTest {

    @Test
    public void testToString() {
        // Use a concrete subclass of Compressor
        Compressor compressor = new GZIPCompression();

        // The toString implementation should return the fully‑qualified class name
        String expected = GZIPCompression.class.getName();
        String actual = compressor.toString();

        assertEquals("Compressor.toString() should return the class name", expected, actual);
    }
}
