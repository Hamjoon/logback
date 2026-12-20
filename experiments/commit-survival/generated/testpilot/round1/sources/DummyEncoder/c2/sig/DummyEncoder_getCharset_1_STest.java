package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class DummyEncoder_getCharset_1_STest {

    @Test
    public void testGetCharset() {
        // Arrange: create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Act: retrieve the charset
        java.nio.charset.Charset charset = encoder.getCharset();

        // Assert: the charset should be non‑null and equal to the default UTF‑8 constant
        assertNotNull("Charset should not be null", charset);
        assertEquals("Default charset should be UTF-8", CoreConstants.UTF_8, charset);
    }
}
