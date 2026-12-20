package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoder_encodeString_4_STest {

    @Test
    public void testEncodeString() {
        DummyEncoder encoder = new DummyEncoder();

        // normal string
        String input = "logback-test";
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Encoded bytes should match UTF‑8 representation of the input string",
                expected, encoder.encodeString(input));

        // null handling
        assertNull("Encoding a null string should return null", encoder.encodeString(null));
    }
}
