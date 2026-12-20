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
        DummyEncoder encoder = new DummyEncoder();

        // 1. When charset is null, encodeString should use the platform default charset.
        encoder.setCharset(null);
        String plain = "plainText";
        byte[] expectedDefault = plain.getBytes(); // platform default charset
        byte[] actualDefault = encoder.encodeString(plain);
        assertArrayEquals("Encoding with null charset should use platform default charset",
                expectedDefault, actualDefault);

        // 2. When a specific charset is set, encodeString must use that charset.
        encoder.setCharset(StandardCharsets.UTF_8);
        String unicode = "tëst-ß";
        byte[] expectedUtf8 = unicode.getBytes(StandardCharsets.UTF_8);
        byte[] actualUtf8 = encoder.encodeString(unicode);
        assertArrayEquals("Encoding with UTF-8 charset should produce UTF-8 bytes",
                expectedUtf8, actualUtf8);
    }
}
