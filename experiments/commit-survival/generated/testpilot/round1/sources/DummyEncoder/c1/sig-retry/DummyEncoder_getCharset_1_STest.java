package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class DummyEncoder_getCharset_1_STest {

    @Test
    public void testGetCharset() {
        // Arrange: create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Act: retrieve the charset
        java.nio.charset.Charset charset = encoder.getCharset();

        // Assert: the charset should be the default UTF-8
        assertNotNull("Charset should not be null", charset);
        assertThat("Charset should be UTF-8 as defined by StandardCharsets", charset, is(StandardCharsets.UTF_8));
    }
}
