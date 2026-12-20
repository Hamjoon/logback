package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_encode_3_STest {

    @Test
    public void testEncode() {
        // Arrange: create a DummyEncoder for String events and start it (EncoderBase requires start)
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.start();

        // Act: encode a simple string event
        String event = "sample-event";
        byte[] encoded = encoder.encode(event);

        // Assert: the encoded bytes should equal the event string followed by the line separator
        String expectedString = event + CoreConstants.LINE_SEPARATOR;
        byte[] expectedBytes = expectedString.getBytes();

        assertNotNull("Encoded result should not be null", encoded);
        assertArrayEquals("Encoded bytes do not match expected output", expectedBytes, encoded);
    }
}
