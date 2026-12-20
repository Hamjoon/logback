package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.assertEquals;

public class DummyEncoder_getCharset_1_SBTest {

    @Test
    public void testGetCharset() {
        // Arrange: create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Assert: the default charset should be CoreConstants.DEFAULT_CHARSET (as a Charset)
        Charset defaultCharset = Charset.forName(CoreConstants.DEFAULT_CHARSET);
        assertEquals(defaultCharset, encoder.getCharset());

        // Act: change the charset to a different one
        Charset isoCharset = Charset.forName("ISO-8859-1");
        encoder.setCharset(isoCharset);

        // Assert: getCharset should now return the newly set charset
        assertEquals(isoCharset, encoder.getCharset());
    }
}
