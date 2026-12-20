package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_encode_1_SBTest {

    @Test
    public void testEncode() {
        // Arrange
        EchoEncoder<String> encoder = new EchoEncoder<>();
        String event = "hello";

        // Act
        byte[] actual = encoder.encode(event);

        // Assert
        String expectedString = event + CoreConstants.LINE_SEPARATOR;
        byte[] expected = expectedString.getBytes();
        assertArrayEquals(expected, actual);
    }
}
