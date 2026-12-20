package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DummyEncoder#encodeString(String)}.
 */
public class DummyEncoder_encodeString_4_STest {

    @Test
    public void testEncodeString() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        String sample = "Logback‑Test‑🚀";
        // Expected byte representation using UTF‑8 (the charset used by DummyEncoder)
        byte[] expected = sample.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] actual = encoder.encodeString(sample);

        // Assert
        assertArrayEquals("Encoded bytes must match UTF‑8 representation of the input string",
                expected, actual);

        // Additional sanity checks within the same test method
        assertArrayEquals("Empty string should encode to an empty byte array",
                new byte[0], encoder.encodeString(""));

        // Null handling – DummyEncoder is expected to return an empty array for null input
        assertArrayEquals("Null input should encode to an empty byte array",
                new byte[0], encoder.encodeString(null));
    }
}
