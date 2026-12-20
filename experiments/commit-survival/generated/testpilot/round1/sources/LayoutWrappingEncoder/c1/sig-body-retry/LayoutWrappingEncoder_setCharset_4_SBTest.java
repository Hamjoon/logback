package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setCharset_4_SBTest {

    @Test
    public void testSetCharset() {
        // Simple Layout that returns the event string unchanged
        Layout<String> layout = new Layout<String>() {
            @Override
            public String doLayout(String event) {
                return event;
            }

            @Override
            public String getContentType() {
                // Minimal implementation – not used by the test
                return "text/plain";
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public void setContext(ch.qos.logback.core.Context context) {
                // no‑op
            }

            @Override
            public ch.qos.logback.core.Context getContext() {
                return null;
            }

            @Override
            public void addError(String msg) {
                // no‑op
            }

            @Override
            public void addError(String msg, Throwable ex) {
                // no‑op
            }

            @Override
            public void addInfo(String msg) {
                // no‑op
            }

            @Override
            public void addInfo(String msg, Throwable ex) {
                // no‑op
            }

            @Override
            public void addWarn(String msg) {
                // no‑op
            }

            @Override
            public void addWarn(String msg, Throwable ex) {
                // no‑op
            }
        };

        // Create the encoder and configure it
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        // Test with UTF‑8 charset
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        encoder.start();                     // encoder must be started before encoding
        byte[] utf8Bytes = encoder.encode("café");
        encoder.stop();                      // clean up

        // "café" in UTF‑8 is 5 bytes: c a f + two‑byte é
        assertEquals("UTF‑8 encoding should produce 5 bytes", 5, utf8Bytes.length);
        // Verify the last two bytes correspond to UTF‑8 representation of 'é' (0xC3 0xA9)
        assertEquals((byte) 0xC3, utf8Bytes[3]);
        assertEquals((byte) 0xA9, utf8Bytes[4]);

        // Test with ISO‑8859‑1 charset
        Charset iso = StandardCharsets.ISO_8859_1;
        encoder.setCharset(iso);
        encoder.start();                     // restart after changing charset
        byte[] isoBytes = encoder.encode("café");
        encoder.stop();

        // "café" in ISO‑8859‑1 is 4 bytes: c a f + single‑byte é (0xE9)
        assertEquals("ISO‑8859‑1 encoding should produce 4 bytes", 4, isoBytes.length);
        assertEquals((byte) 0xE9, isoBytes[3]);

        // Ensure the byte arrays differ, confirming charset change took effect
        assertFalse("Byte arrays for different charsets must differ", Arrays.equals(utf8Bytes, isoBytes));
    }
}
