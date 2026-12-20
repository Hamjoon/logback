package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;

/**
 * Tests for {@link DummyEncoder#getCharset()}.
 */
public class DummyEncoder_getCharset_1_SBTest {

    @Test
    public void testGetCharset() {
        // Arrange: create a new DummyEncoder instance.
        DummyEncoder encoder = new DummyEncoder();

        // Act & Assert: the default charset should be the one defined by CoreConstants.
        Charset expectedDefault = Charset.forName(CoreConstants.DEFAULT_CHARSET);
        assertEquals("Default charset should be CoreConstants.DEFAULT_CHARSET",
                expectedDefault, encoder.getCharset());

        // Change the charset to a different one.
        Charset isoCharset = Charset.forName("ISO-8859-1");
        encoder.setCharset(isoCharset);

        // Verify that getCharset now returns the newly set charset.
        assertEquals("Charset should reflect the value set via setCharset()", isoCharset, encoder.getCharset());
    }
}
