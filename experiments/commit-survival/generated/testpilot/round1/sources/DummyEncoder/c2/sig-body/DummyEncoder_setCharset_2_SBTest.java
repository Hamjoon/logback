package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoder_setCharset_2_SBTest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        Charset expected = StandardCharsets.UTF_8;

        // Act
        encoder.setCharset(expected);

        // Assert – use reflection to read the private 'charset' field
        Field charsetField = DummyEncoder.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        Object actual = charsetField.get(encoder);
        assertEquals("Charset should be set to UTF-8", expected, actual);

        // Also verify that setting a null charset works (no exception and field becomes null)
        encoder.setCharset(null);
        Object actualNull = charsetField.get(encoder);
        assertNull("Charset should be null after setting null", actualNull);
    }
}
