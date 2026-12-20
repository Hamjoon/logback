package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DummyEncoder#encode(Object)}.
 */
public class DummyEncoder_encode_3_STest {

    @Test
    public void testEncode() {
        // Arrange: create and start a DummyEncoder for String events
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.start();

        // Act & Assert: normal string encoding
        String message = "Hello, Logback!";
        byte[] encoded = encoder.encode(message);
        assertArrayEquals(message.getBytes(StandardCharsets.UTF_8), encoded);

        // Act & Assert: empty string encoding
        String empty = "";
        byte[] encodedEmpty = encoder.encode(empty);
        assertArrayEquals(empty.getBytes(StandardCharsets.UTF_8), encodedEmpty);

        // Act & Assert: null event should yield null (as per EncoderBase contract)
        assertNull(encoder.encode(null));

        // Cleanup
        encoder.stop();
    }
}
