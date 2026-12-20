package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_encode_3_STest {

    @Test
    public void testEncode() {
        // Arrange: create a DummyEncoder and start it (EncoderBase requires start)
        DummyEncoder<String> encoder = new DummyEncoder<>();
        encoder.start();

        // Act: encode a simple string event
        String event = "sample-event";
        byte[] encoded = encoder.encode(event);

        // Assert: DummyEncoder always encodes the constant string "dummy"
        byte[] expectedBytes = "dummy".getBytes();

        assertNotNull("Encoded result should not be null", encoded);
        assertArrayEquals("Encoded bytes do not match expected output", expectedBytes, encoded);
    }
}
