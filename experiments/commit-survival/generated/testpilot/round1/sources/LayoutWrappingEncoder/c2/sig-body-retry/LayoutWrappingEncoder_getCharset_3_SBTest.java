package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class LayoutWrappingEncoder_getCharset_3_SBTest {

    @Test
    public void testGetCharset() {
        // When no charset is set, the getter should return null
        LayoutWrappingEncoder<String> encoderWithoutCharset = new LayoutWrappingEncoder<>();
        assertNull("Charset should be null when not set", encoderWithoutCharset.getCharset());

        // After setting a charset, the getter must return the same instance
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        assertEquals("Getter should return the charset that was set", utf8, encoder.getCharset());
    }
}
