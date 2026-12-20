package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import static org.junit.Assert.*;

public class DummyEncoder_setCharset_2_SBTest {

    @Test
    public void testSetCharset() {
        // Arrange: create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Act: set a specific charset
        Charset utf8 = Charset.forName("UTF-8");
        encoder.setCharset(utf8);

        // Assert: the encoder's charset should be the one we set
        assertEquals("Charset should be UTF-8 after setCharset", utf8, encoder.getCharset());

        // Act: change to another charset
        Charset iso = Charset.forName("ISO-8859-1");
        encoder.setCharset(iso);

        // Assert: the charset should reflect the new value
        assertEquals("Charset should be ISO-8859-1 after second setCharset", iso, encoder.getCharset());
    }
}
