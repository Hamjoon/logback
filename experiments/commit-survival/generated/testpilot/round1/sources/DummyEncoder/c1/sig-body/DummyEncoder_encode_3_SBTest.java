package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_encode_3_SBTest {

    @Test
    public void testEncode() {
        // Arrange: create a DummyEncoder instance and a sample event
        DummyEncoder<String> encoder = new DummyEncoder<>();
        String event = "sample-event";

        // Act: encode the event
        byte[] encoded = encoder.encode(event);

        // Assert: the result should not be null and must contain the event text
        // followed by the standard line separator defined by CoreConstants
        assertNotNull("Encoded byte array should not be null", encoded);
        String decoded = new String(encoded);
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertEquals("Encoded string does not match expected format", expected, decoded);
    }
}
