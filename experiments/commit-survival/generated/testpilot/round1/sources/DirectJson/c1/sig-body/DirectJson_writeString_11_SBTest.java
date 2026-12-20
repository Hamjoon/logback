package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_writeString_11_SBTest {

    @Test
    public void testWriteString() throws Exception {
        // Create a DirectJson with enough capacity
        DirectJson dj = new DirectJson(64);

        // ---- Test with a normal non‑empty string ----
        dj.writeString("abc");

        // Access the private ByteBuffer 'buffer' field (same package, but may be private)
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buf = (ByteBuffer) bufferField.get(dj);
        buf.flip(); // prepare for reading

        byte[] actual = new byte[buf.remaining()];
        buf.get(actual);
        byte[] expected = new byte[] { '"', 'a', 'b', 'c', '"', ':' };
        assertArrayEquals("Buffer content for \"abc\" is incorrect", expected, actual);

        // ---- Test with an empty string ----
        // Reset the buffer for a fresh write
        buf.clear();
        dj.writeString("");

        buf.flip();
        byte[] actualEmpty = new byte[buf.remaining()];
        buf.get(actualEmpty);
        byte[] expectedEmpty = new byte[] { '"', '"', ':' };
        assertArrayEquals("Buffer content for empty string is incorrect", expectedEmpty, actualEmpty);
    }
}
