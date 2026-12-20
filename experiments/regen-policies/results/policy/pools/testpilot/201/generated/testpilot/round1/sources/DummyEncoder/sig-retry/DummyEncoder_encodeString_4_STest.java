package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DummyEncoder#encodeString(String)}.
 */
public class DummyEncoder_encodeString_4_STest {

    @Test
    public void testEncodeString_normalCases() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        String sample = "Logback‑Test‑🚀";

        // Expected byte representation using UTF‑8 (the charset used by DummyEncoder)
        byte[] expected = sample.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] actual = encoder.encodeString(sample);

        // Assert
        assertArrayEquals(
                "Encoded bytes must match UTF‑8 representation of the input string",
                expected,
                actual);

        // Empty string should encode to an empty byte array
        assertArrayEquals(
                "Empty string should encode to an empty byte array",
                new byte[0],
                encoder.encodeString(""));
    }

    /**
     * {@link DummyEncoder#encodeString(String)} does not accept {@code null} and is expected
     * to throw a {@link NullPointerException} when {@code null} is passed.
     */
    @Test(expected = NullPointerException.class)
    public void testEncodeString_nullInput() {
        new DummyEncoder().encodeString(null);
    }
}
