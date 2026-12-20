package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_encodeString_4_STest {

    @Test
    public void testEncodeString() {
        DummyEncoder encoder = new DummyEncoder();

        // normal string
        String input = "logback-test";
        byte[] expected = input.getBytes(CoreConstants.UTF8_CHARSET);
        assertArrayEquals("Encoded bytes should match UTF‑8 representation of the input string",
                expected, encoder.encodeString(input));

        // null handling
        assertNull("Encoding a null string should return null", encoder.encodeString(null));
    }
}
