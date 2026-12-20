package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EchoEncoder_encode_1_SBTest {

    @Test
    public void testEncode() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // Test with a normal (non‑null) event
        String event = "sample";
        byte[] result = encoder.encode(event);
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);

        // Test with a null event – the concatenation yields the string "null"
        byte[] nullResult = encoder.encode(null);
        String expectedNull = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedNull.getBytes(), nullResult);
    }
}
