package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DummyEncoder_encode_3_STest {

    @Test
    public void testEncode() {
        // Arrange: create and start the encoder
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.start();

        // Act: encode a simple string event
        String event = "sample event";
        byte[] encoded = encoder.encode(event);

        // Assert: the result must not be null
        assertNotNull(encoded);

        // Convert back to a string using the same charset the encoder uses
        String decoded = new String(encoded, StandardCharsets.UTF_8);
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertEquals("Encoded bytes should represent the event followed by the line separator",
                     expected, decoded);

        // Additional sanity checks
        // A second call should produce an equal but distinct byte array
        byte[] second = encoder.encode(event);
        assertNotSame("Each encode call should return a new byte array instance", encoded, second);
        assertArrayEquals("Subsequent encode calls must produce identical byte content", encoded, second);

        // Clean up
        encoder.stop();
    }
}
