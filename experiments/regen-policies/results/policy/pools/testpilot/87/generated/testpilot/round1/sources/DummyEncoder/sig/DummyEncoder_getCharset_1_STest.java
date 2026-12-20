package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Test class for {@link DummyEncoder#getCharset()}.
 */
public class DummyEncoder_getCharset_1_STest {

    @Test
    public void testGetCharset() {
        // Create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Verify that the default charset is the one defined by CoreConstants
        assertEquals("Default charset should match CoreConstants.DEFAULT_CHARSET",
                CoreConstants.DEFAULT_CHARSET, encoder.getCharset());

        // Change the charset to a different value
        Charset newCharset = StandardCharsets.UTF_16;
        encoder.setCharset(newCharset);

        // Verify that getCharset returns the newly set charset
        assertEquals("Charset should be updated to the newly set value",
                newCharset, encoder.getCharset());
    }
}
