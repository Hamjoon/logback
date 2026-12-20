package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DummyEncoder#encodeString(String)}.
 */
public class DummyEncoder_encodeString_4_SBTest {

    @Test
    public void testEncodeString() {
        DummyEncoder encoder = new DummyEncoder();

        // 1. When charset is null the method should use the platform default charset.
        encoder.setCharset(null);
        String sample = "JUnit‑Test – äöüß";
        byte[] expectedDefault = sample.getBytes(); // platform default charset
        assertArrayEquals("Bytes should be encoded with the platform default charset when charset is null",
                expectedDefault, encoder.encodeString(sample));

        // 2. When a specific charset is set the method must use it.
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] expectedUtf8 = sample.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Bytes should be encoded with UTF‑8 when charset is set to UTF‑8",
                expectedUtf8, encoder.encodeString(sample));

        // 3. Verify that a different charset yields a different byte array (optional sanity check).
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        byte[] expectedIso = sample.getBytes(StandardCharsets.ISO_8859_1);
        assertArrayEquals("Bytes should be encoded with ISO‑8859‑1 when charset is set accordingly",
                expectedIso, encoder.encodeString(sample));
    }
}
