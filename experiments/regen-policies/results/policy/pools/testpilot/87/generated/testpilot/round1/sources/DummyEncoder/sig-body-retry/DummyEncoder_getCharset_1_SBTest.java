package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Test class for {@link DummyEncoder#getCharset()}.
 */
public class DummyEncoder_getCharset_1_SBTest {

    @Test
    public void testGetCharset() {
        // Create a new DummyEncoder instance.
        DummyEncoder encoder = new DummyEncoder();

        // Verify the default charset (as defined in CoreConstants).
        // CoreConstants does not expose a UTF_8 constant in this version,
        // so we use the standard Java constant.
        assertEquals("Default charset should be UTF-8",
                StandardCharsets.UTF_8, encoder.getCharset());

        // Change the charset to a different one.
        Charset isoCharset = Charset.forName("ISO-8859-1");
        encoder.setCharset(isoCharset);

        // Verify that getCharset returns the newly set charset.
        assertEquals("Charset should reflect the value set via setCharset",
                isoCharset, encoder.getCharset());
    }
}
