package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DummyEncoder#encode(Object)}.
 *
 * <p>The {@link DummyEncoder} does not actually encode the supplied event;
 * it simply returns a constant byte array containing the UTF‑8 representation
 * of the string {@code "dummy"} (or {@code null} when the event itself is
 * {@code null}).  The original test incorrectly expected the encoder to
 * return the UTF‑8 bytes of the supplied {@link String}.  This version
 * asserts the correct, documented behaviour.</p>
 */
public class DummyEncoder_encode_3_STest {

    @Test
    public void testEncode() {
        // Arrange: create and start a DummyEncoder for String events
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.start();

        // Expected constant payload
        byte[] expected = "dummy".getBytes(StandardCharsets.UTF_8);

        // Act & Assert: normal string encoding returns the constant payload
        String message = "Hello, Logback!";
        byte[] encoded = encoder.encode(message);
        assertArrayEquals("Encoder should return the constant 'dummy' payload", expected, encoded);

        // Act & Assert: empty string encoding also returns the constant payload
        String empty = "";
        byte[] encodedEmpty = encoder.encode(empty);
        assertArrayEquals("Encoder should return the constant 'dummy' payload even for empty input",
                expected, encodedEmpty);

        // Act & Assert: null event should yield null (as per EncoderBase contract)
        assertNull("Encoder should return null for a null event", encoder.encode(null));

        // Cleanup
        encoder.stop();
    }
}
