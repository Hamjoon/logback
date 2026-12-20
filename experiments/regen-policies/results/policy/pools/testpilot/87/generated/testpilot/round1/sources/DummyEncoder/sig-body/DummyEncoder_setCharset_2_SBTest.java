package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.Charset;

/**
 * Tests for {@link DummyEncoder#setCharset(Charset)}.
 */
public class DummyEncoder_setCharset_2_SBTest {

    @Test
    public void testSetCharset() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // Act & Assert – set a non‑null charset and verify it is stored
        Charset utf8 = Charset.forName("UTF-8");
        encoder.setCharset(utf8);
        assertEquals("Charset should be set to UTF‑8", utf8, encoder.getCharset());

        // Act & Assert – set a different charset and verify the change
        Charset iso = Charset.forName("ISO-8859-1");
        encoder.setCharset(iso);
        assertEquals("Charset should be updated to ISO‑8859‑1", iso, encoder.getCharset());

        // Act & Assert – set null and verify that the encoder reports null
        encoder.setCharset(null);
        assertNull("Charset should be null after setting null", encoder.getCharset());
    }
}
