package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.ByteBuffer;
import java.lang.reflect.Field;

/**
 * Fixed version of DirectJson_writeString_11_SBTest.
 *
 * The original test tried to use a non‑existent DirectJson(int) constructor.
 * DirectJson only provides a no‑arg constructor, so the test now creates
 * instances with that constructor and uses a fresh instance for each sub‑test.
 */
public class DirectJson_writeString_11_SBTest {

    @Test
    public void testWriteString() throws Exception {
        // ---- Test with a normal non‑empty string ----
        DirectJson dj = new DirectJson();          // use the no‑arg constructor
        dj.writeString("abc");                     // write the string

        // Access the private ByteBuffer 'buffer' field via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buf = (ByteBuffer) bufferField.get(dj);
        buf.flip();                                 // prepare for reading

        byte[] actual = new byte[buf.remaining()];
        buf.get(actual);
        byte[] expected = new byte[] { '"', 'a', 'b', 'c', '"', ':' };
        assertArrayEquals("Buffer content for \"abc\" is incorrect", expected, actual);

        // ---- Test with an empty string ----
        // Use a fresh DirectJson instance to avoid re‑using the same buffer
        DirectJson djEmpty = new DirectJson();
        djEmpty.writeString("");

        // Retrieve and read the buffer from the second instance
        ByteBuffer bufEmpty = (ByteBuffer) bufferField.get(djEmpty);
        bufEmpty.flip();

        byte[] actualEmpty = new byte[bufEmpty.remaining()];
        bufEmpty.get(actualEmpty);
        byte[] expectedEmpty = new byte[] { '"', '"', ':' };
        assertArrayEquals("Buffer content for empty string is incorrect", expectedEmpty, actualEmpty);
    }
}
