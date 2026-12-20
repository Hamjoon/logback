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
 * Tests for {@link DummyEncoder#getCharset()}.
 */
public class DummyEncoder_getCharset_1_SBTest {

    @Test
    public void testGetCharset() {
        // Create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // By default the charset should be null (EncoderBase does not set a default)
        assertNull("Charset should be null before it is set", encoder.getCharset());

        // Define a charset to use for the test
        Charset utf8 = Charset.forName("UTF-8");

        // Set the charset on the encoder
        encoder.setCharset(utf8);

        // Verify that getCharset returns the charset we just set
        assertEquals("getCharset should return the charset that was set", utf8, encoder.getCharset());

        // Change the charset to a different value and verify again
        Charset iso8859 = Charset.forName("ISO-8859-1");
        encoder.setCharset(iso8859);
        assertEquals("getCharset should reflect the most recent charset assignment", iso8859, encoder.getCharset());
    }
}
