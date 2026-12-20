package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setCharset_4_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a concrete layout that supports charset handling
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        LayoutBase<String> concreteLayout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return event; // simple pass‑through implementation
            }
        };
        encoder.setLayout(concreteLayout);

        Charset utf8 = StandardCharsets.UTF_8;

        // Act: set the charset on the encoder
        encoder.setCharset(utf8);

        // Assert: the encoder's charset field is updated
        assertEquals("Encoder charset should be the one that was set", utf8, encoder.getCharset());

        // Verify that the layout received the same charset
        assertEquals("Layout charset should be updated by the encoder", utf8, concreteLayout.getCharset());
    }
}
