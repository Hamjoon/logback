package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DummyEncoder#encodeString(String)}.
 */
public class DummyEncoder_encodeString_4_SBTest {

    @Test
    public void testEncodeString() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // 1) When charset is null, the platform default charset should be used.
        encoder.setCharset(null);
        String sample = "Logback‑Test‑Δ"; // include a non‑ASCII character to make charset differences visible
        byte[] expectedDefault = sample.getBytes(); // platform default charset
        byte[] actualDefault = encoder.encodeString(sample);
        assertArrayEquals("Bytes should be encoded with the platform default charset when charset is null",
                expectedDefault, actualDefault);

        // 2) When a specific charset is set, that charset must be used.
        Charset utf16 = StandardCharsets.UTF_16;
        encoder.setCharset(utf16);
        byte[] expectedUtf16 = sample.getBytes(utf16);
        byte[] actualUtf16 = encoder.encodeString(sample);
        assertArrayEquals("Bytes should be encoded with the explicitly set charset (UTF‑16)",
                expectedUtf16, actualUtf16);
    }
}
