package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DummyEncoder_encode_3_SBTest {

    @Test
    public void testEncode() {
        // Arrange
        DummyEncoder<String> encoder = new DummyEncoder<>();
        String event = "Hello, Logback!";

        // Act
        byte[] result = encoder.encode(event);

        // Assert
        byte[] expected = event.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(
                "Encoded bytes should match the UTF‑8 representation of the input string",
                expected,
                result);
    }
}
