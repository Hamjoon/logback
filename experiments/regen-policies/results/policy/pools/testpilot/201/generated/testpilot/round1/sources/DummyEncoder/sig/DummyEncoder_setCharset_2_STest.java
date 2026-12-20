package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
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
        // Arrange: create a fresh encoder instance.
        DummyEncoder encoder = new DummyEncoder();

        // The default charset should be the one defined by CoreConstants.
        Charset defaultCharset = CoreConstants.DEFAULT_CHARSET;
        assertEquals("Default charset should be CoreConstants.DEFAULT_CHARSET",
                defaultCharset, encoder.getCharset());

        // Act: set a new charset.
        Charset newCharset = StandardCharsets.ISO_8859_1;
        encoder.setCharset(newCharset);

        // Assert: the encoder now reports the newly set charset.
        assertEquals("Encoder charset should be updated after setCharset call",
                newCharset, encoder.getCharset());

        // Act again with another charset to ensure mutability.
        Charset anotherCharset = StandardCharsets.UTF_16;
        encoder.setCharset(anotherCharset);

        // Assert: the encoder reflects the latest charset.
        assertEquals("Encoder charset should reflect the most recent setCharset call",
                anotherCharset, encoder.getCharset());
    }
}
