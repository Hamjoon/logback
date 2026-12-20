package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

public class DirectJson_writeString_11_SBTest {

    @Test
    public void testWriteString() throws Exception {
        // ---- test with a non‑empty string ----
        DirectJson dj1 = new DirectJson();                     // use no‑arg constructor
        // inject a buffer with enough capacity
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj1, ByteBuffer.allocate(20));

        dj1.writeString("abc");                               // expected: "abc":
        // access the private ByteBuffer
        ByteBuffer buf1 = (ByteBuffer) bufferField.get(dj1);
        buf1.flip();                                           // prepare for reading
        byte[] actual1 = new byte[buf1.remaining()];
        buf1.get(actual1);
        byte[] expected1 = new byte[] { '"', 'a', 'b', 'c', '"', ':' };
        assertArrayEquals("Buffer content for \"abc\" is incorrect", expected1, actual1);
        assertEquals("Buffer position after writeString(\"abc\")", expected1.length, actual1.length);

        // ---- test with an empty string ----
        DirectJson dj2 = new DirectJson();                     // use no‑arg constructor
        // inject a buffer with enough capacity
        bufferField.set(dj2, ByteBuffer.allocate(10));

        dj2.writeString("");
        ByteBuffer buf2 = (ByteBuffer) bufferField.get(dj2);
        buf2.flip();
        byte[] actual2 = new byte[buf2.remaining()];
        buf2.get(actual2);
        byte[] expected2 = new byte[] { '"', '"', ':' };
        assertArrayEquals("Buffer content for empty string is incorrect", expected2, actual2);
        assertEquals("Buffer position after writeString(\"\")", expected2.length, actual2.length);
    }
}
