package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link EchoEncoder#encode(Object)}.
 */
public class EchoEncoder_encode_1_STest {

    @Test
    public void testEncode() {
        // Prepare a concrete encoder instance for String events
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // Life‑cycle start is required by EncoderBase before use
        encoder.start();

        // 1. Encode a non‑null event and verify the byte content
        String event = "Hello, Logback!";
        byte[] expected = event.getBytes(StandardCharsets.UTF_8);
        byte[] actual = encoder.encode(event);
        assertNotNull("Encoded bytes should not be null for a non‑null event", actual);
        assertArrayEquals("Encoded bytes must match the UTF‑8 representation of the event string",
                expected, actual);

        // 2. Encode a null event and verify that the result is null
        assertNull("Encoded bytes should be null when the event is null", encoder.encode(null));

        // Clean up
        encoder.stop();
    }
}
