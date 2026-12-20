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

        // Act & Assert for a normal string
        String event = "testMessage";
        byte[] result = encoder.encode(event);
        byte[] expected = (event + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("Encoded bytes should match the event plus line separator", expected, result);

        // Act & Assert for a null event (null is converted to the string "null")
        byte[] nullResult = encoder.encode(null);
        byte[] nullExpected = ("null" + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals("Encoding null should produce the string \"null\" plus line separator", nullExpected, nullResult);
    }
}
