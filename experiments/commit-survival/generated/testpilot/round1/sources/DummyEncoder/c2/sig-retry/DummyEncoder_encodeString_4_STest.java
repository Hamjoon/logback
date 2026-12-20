package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Test class for {@link DummyEncoder#encodeString(String)}.
 */
public class DummyEncoder_encodeString_4_STest {

    @Test
    public void testEncodeString() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        String input = "Hello, 世界"; // contains both ASCII and non‑ASCII characters

        // Act
        byte[] actual = encoder.encodeString(input);

        // Assert
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Encoded bytes should match UTF‑8 representation of the input string", expected, actual);
    }
}
