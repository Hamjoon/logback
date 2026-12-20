package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class DummyEncoder_encode_3_SBTest {

    @Test
    public void testEncode() {
        // Create a DummyEncoder for String events
        DummyEncoder<String> encoder = new DummyEncoder<>();

        // ---- Test normal (non‑null) encoding ----
        String input = "TestMessage";
        byte[] expected = input.getBytes(CoreConstants.UTF8_CHARSET);
        byte[] actual = encoder.encode(input);
        assertArrayEquals(
                "Encoded bytes should match the UTF‑8 representation of the input string",
                expected,
                actual
        );

        // ---- Test null handling ----
        assertNull(
                "Encoding a null event should return null",
                encoder.encode(null)
        );
    }
}
