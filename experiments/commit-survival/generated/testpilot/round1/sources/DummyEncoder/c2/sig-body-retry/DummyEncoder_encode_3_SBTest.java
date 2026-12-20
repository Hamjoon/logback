package ch.qos.logback.core.testUtil;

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

        // The DummyEncoder implementation ignores the supplied event and always
        // returns the byte representation of the literal string "dummy".
        String payload = "Hello, Logback!";
        byte[] expected = "dummy".getBytes(StandardCharsets.UTF_8);

        // Act: encode the payload
        byte[] actual = encoder.encode(payload);

        // Assert: the returned byte array matches the expected constant output
        assertArrayEquals(
                "Encoded bytes should match the constant output of DummyEncoder (\"dummy\")",
                expected,
                actual);
    }
}
