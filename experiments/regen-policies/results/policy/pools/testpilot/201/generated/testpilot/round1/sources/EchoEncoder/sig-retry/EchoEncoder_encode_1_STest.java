package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EchoEncoder_encode_1_STest {

    @Test
    public void testEncode() {
        // Create an EchoEncoder instance (raw type is sufficient for the test)
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // ---- Test encoding of a regular object (String) ----
        String message = "hello world";
        byte[] expectedBytes = message.getBytes(StandardCharsets.UTF_8);
        byte[] actualBytes = encoder.encode(message);
        assertArrayEquals(
                "Encoded bytes of a String should match its UTF‑8 representation",
                expectedBytes, actualBytes);

        // ---- Test encoding of a byte[] (should be returned unchanged) ----
        byte[] rawBytes = new byte[] { 1, 2, 3, 4, 5 };
        byte[] returnedBytes = encoder.encode(rawBytes);
        // The same instance should be returned
        assertSame(
                "When encoding a byte[] the same instance must be returned",
                rawBytes, returnedBytes);
        // And the content must be identical
        assertArrayEquals(
                "Returned byte[] content must be unchanged",
                rawBytes, returnedBytes);
    }
}
