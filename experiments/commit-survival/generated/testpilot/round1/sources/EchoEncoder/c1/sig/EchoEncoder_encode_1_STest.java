package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_encode_1_STest {

    @Test
    public void testEncode() {
        // Create an EchoEncoder for String events
        EchoEncoder<String> encoder = new EchoEncoder<>();
        // No need to start the encoder for this simple test, but calling start() mirrors typical usage
        encoder.start();

        // Normal (non‑null) event
        String event = "sample event";
        byte[] expected = event.getBytes(CoreConstants.UTF8_CHARSET);
        byte[] actual = encoder.encode(event);
        assertArrayEquals("Encoded bytes should match the UTF‑8 representation of the event's toString()", expected, actual);

        // Null event should yield null
        assertNull("Encoding a null event should return null", encoder.encode(null));
    }
}
