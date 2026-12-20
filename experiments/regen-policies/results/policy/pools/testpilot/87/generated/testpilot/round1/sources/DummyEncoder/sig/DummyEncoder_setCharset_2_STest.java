package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DummyEncoder#setCharset(Charset)}.
 */
public class DummyEncoder_setCharset_2_STest {

    @Test
    public void testSetCharset() {
        // Arrange: create a fresh encoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Pre‑condition: the charset should be null (EncoderBase does not set a default until start)
        assertNull("Initial charset should be null", encoder.getCharset());

        // Act: set a specific charset
        Charset expected = StandardCharsets.ISO_8859_1;
        encoder.setCharset(expected);

        // Assert: the encoder now reports the charset we set
        assertEquals("Charset should be updated to the value passed to setCharset()", expected, encoder.getCharset());
    }
}
