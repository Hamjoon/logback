package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import java.nio.charset.Charset;
import static org.junit.Assert.*;

public class DummyEncoder_getCharset_1_STest {

    @Test
    public void testGetCharset() {
        // Create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Verify that the default charset is not null (EncoderBase defines a default)
        Charset defaultCharset = encoder.getCharset();
        assertNotNull("Default charset should not be null", defaultCharset);

        // Change the charset to a known value
        Charset isoCharset = Charset.forName("ISO-8859-1");
        encoder.setCharset(isoCharset);

        // Verify that getCharset returns the charset that was set
        assertEquals("Charset should be the one that was set", isoCharset, encoder.getCharset());
    }
}
