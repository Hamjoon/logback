package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.assertArrayEquals;

public class LayoutWrappingEncoder_setCharset_4_SBTest {

    @Test
    public void testSetCharset() {
        // Create the encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Minimal Layout implementation that simply returns the event string
        Layout<String> layout = new Layout<String>() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public String getContentType() { return "text/plain"; }
            @Override public String doLayout(String event) { return event; }
        };

        // Wire the layout into the encoder
        encoder.setLayout(layout);

        // First charset: UTF‑8
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        encoder.start();                     // start the encoder (checks layout, etc.)

        String message = "café";             // contains a non‑ASCII character
        byte[] utf8Encoded = encoder.encode(message);
        assertArrayEquals(message.getBytes(utf8), utf8Encoded);

        // Change charset to ISO‑8859‑1 and verify that the encoder respects the new setting
        Charset iso = StandardCharsets.ISO_8859_1;
        encoder.setCharset(iso);             // charset can be changed after start()
        byte[] isoEncoded = encoder.encode(message);
        assertArrayEquals(message.getBytes(iso), isoEncoded);
    }
}
