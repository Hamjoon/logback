package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EchoEncoder_encode_1_STest {

    @Test
    public void testEncode() {
        // Arrange: create an EchoEncoder for String events
        EchoEncoder<String> encoder = new EchoEncoder<>();

        // Act & Assert: non‑null event should be encoded to its UTF‑8 bytes
        String event = "LogbackTestEvent";
        byte[] expected = event.getBytes(StandardCharsets.UTF_8);
        byte[] actual = encoder.encode(event);
        assertArrayEquals(
                "Encoded bytes should match UTF‑8 representation of the event string",
                expected, actual);

        // Act & Assert: null event should result in a null byte array
        assertNull("Encoding a null event should return null", encoder.encode(null));
    }
}
