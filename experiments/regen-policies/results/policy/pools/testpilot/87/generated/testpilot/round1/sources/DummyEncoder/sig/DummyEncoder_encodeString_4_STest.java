package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DummyEncoder#encodeString(String)}.
 */
public class DummyEncoder_encodeString_4_STest {

    @Test
    public void testEncodeString() {
        DummyEncoder encoder = new DummyEncoder();

        // a string containing ASCII, a Latin‑1 symbol and a Unicode emoji
        String input = "Logback © \uD83D\uDE00";

        // expected UTF‑8 byte representation
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);

        // actual result from the method under test
        byte[] actual = encoder.encodeString(input);

        // verify the content matches
        assertArrayEquals("Encoded bytes must match UTF‑8 representation of the input string",
                expected, actual);

        // ensure a new array is returned (not the same reference)
        assertNotSame("Method should return a new byte array, not reuse the expected array",
                expected, actual);

        // also verify that an empty string yields an empty byte array
        assertArrayEquals("Empty string should be encoded as an empty byte array",
                new byte[0], encoder.encodeString(""));
    }
}
