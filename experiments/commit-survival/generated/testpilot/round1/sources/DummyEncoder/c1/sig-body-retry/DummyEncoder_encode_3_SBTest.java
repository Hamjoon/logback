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

        // Assert: the result should not be null and must match the constant output of DummyEncoder
        assertNotNull("Encoded byte array should not be null", encoded);
        String decoded = new String(encoded);
        // DummyEncoder is designed to always return the constant string "dummy"
        String expected = "dummy";
        assertEquals("Encoded string does not match expected format", expected, decoded);
    }
}
