package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.GZIPCompressor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Compressor_toString_6_SBTest {

    @Test
    public void testToString() {
        Compressor compressor = new GZIPCompressor();
        String result = compressor.toString();
        assertEquals(GZIPCompressor.class.getName(), result);
    }
}
