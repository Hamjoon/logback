package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoder_encode_3_SBTest {

    @Test
    public void testEncode() {
        // Arrange: create a DummyEncoder for String events
        DummyEncoder<String> encoder = new DummyEncoder<>();
        // EncoderBase requires start() before use
        encoder.start();

        String payload = "Hello, Logback!";
        byte[] expected = payload.getBytes(StandardCharsets.UTF_8);

        // Act: encode the payload
        byte[] actual = encoder.encode(payload);

        // Assert: the returned byte array matches the UTF‑8 representation of the payload
        assertArrayEquals("Encoded bytes should match UTF‑8 bytes of the input string", expected, actual);
    }
}
