package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DummyEncoder_setCharset_2_STest {

    @Test
    public void testSetCharset() {
        // Arrange: create a fresh DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Pre‑condition: the charset should be null (no default set by EncoderBase)
        assertNull("Initial charset should be null", encoder.getCharset());

        // Act: set a specific charset
        Charset expected = StandardCharsets.UTF_8;
        encoder.setCharset(expected);

        // Assert: the encoder now reports the charset we set
        assertEquals("Charset should be set to UTF-8", expected, encoder.getCharset());

        // Act again: change to a different charset
        Charset another = StandardCharsets.ISO_8859_1;
        encoder.setCharset(another);

        // Assert: the charset is updated accordingly
        assertEquals("Charset should be updated to ISO-8859-1", another, encoder.getCharset());
    }
}
