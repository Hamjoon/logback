package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DummyEncoder_setCharset_2_SBTest {

    @Test
    public void testSetCharset() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        Charset utf8 = StandardCharsets.UTF_8;
        Charset iso8859 = StandardCharsets.ISO_8859_1;

        // Act & Assert
        encoder.setCharset(utf8);
        assertEquals("Charset should be UTF-8 after first set", utf8, encoder.getCharset());

        encoder.setCharset(iso8859);
        assertEquals("Charset should be ISO-8859-1 after second set", iso8859, encoder.getCharset());
    }
}
