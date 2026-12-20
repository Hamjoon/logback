package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#writeString(String)}.
 */
public class DirectJson_writeString_11_SBTest {

    @Test
    public void testWriteString() throws Exception {
        // create a DirectJson with enough capacity
        DirectJson dj = new DirectJson(64);

        // invoke the method under test
        dj.writeString("test");

        // obtain the private ByteBuffer field via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        // prepare the buffer for reading
        buffer.flip();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        String actual = new String(bytes, StandardCharsets.US_ASCII);

        // Expected JSON fragment: quoted string followed by the key‑value separator
        // DirectJson uses QUOTE = '"' and KV_SEP = ':'.
        String expected = "\"test\":";
        assertEquals("The JSON output should be a quoted string followed by a colon", expected, actual);
    }
}
