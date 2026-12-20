package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;

/**
 * Tests for {@link DummyEncoder#encode(Object)}.
 */
public class DummyEncoder_encode_3_STest {

    @Test
    public void testEncode() {
        // Arrange: create a DummyEncoder for String events and start it (EncoderBase requires start())
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.start();

        // Use a simple, predictable event
        String event = "DummyEncoderTestMessage";

        // Act: encode the event
        byte[] encoded = encoder.encode(event);

        // Assert: the result must not be null and must match the UTF‑8 bytes of the original string
        assertNotNull("Encoded byte array should not be null", encoded);
        byte[] expected = event.getBytes(Charset.forName(CoreConstants.UTF_8));
        assertArrayEquals("Encoded bytes should match the UTF‑8 representation of the event", expected, encoded);

        // Clean up
        encoder.stop();
    }
}
