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

public class DummyEncoder_encodeString_4_SBTest {

    @Test
    public void testEncodeString() {
        DummyEncoder encoder = new DummyEncoder();

        // Scenario 1: charset is null -> platform default encoding
        encoder.setCharset(null);
        String sample = "LogbackTest";
        byte[] resultDefault = encoder.encodeString(sample);
        assertArrayEquals("Bytes should be encoded using platform default charset when charset is null",
                sample.getBytes(), resultDefault);

        // Scenario 2: charset is explicitly set (e.g., UTF-8)
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] resultUtf8 = encoder.encodeString(sample);
        assertArrayEquals("Bytes should be encoded using the specified charset (UTF-8)",
                sample.getBytes(StandardCharsets.UTF_8), resultUtf8);
    }
}
