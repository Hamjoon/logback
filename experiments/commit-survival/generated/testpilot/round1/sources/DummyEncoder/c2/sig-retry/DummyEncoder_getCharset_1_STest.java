package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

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
        // CoreConstants does not expose a UTF_8 constant; use the JDK standard constant instead
        assertEquals("Default charset should be UTF-8", StandardCharsets.UTF_8, charset);
    }
}
