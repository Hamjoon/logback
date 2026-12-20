package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutWrappingEncoder_getCharset_3_STest {

    @Test
    public void testGetCharset() {
        // Create an encoder without setting a charset.
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // When no charset is set, it should return the JVM default charset.
        Charset defaultCharset = Charset.defaultCharset();
        assertEquals("Expected default charset when none is set", defaultCharset, encoder.getCharset());

        // Set a specific charset and verify that getCharset returns it.
        Charset utf8 = Charset.forName("UTF-8");
        encoder.setCharset(utf8);
        assertEquals("Expected the charset that was set via setCharset()", utf8, encoder.getCharset());
    }
}
