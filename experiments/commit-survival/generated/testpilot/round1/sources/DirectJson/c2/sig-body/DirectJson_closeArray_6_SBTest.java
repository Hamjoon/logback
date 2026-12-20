package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#closeArray()}.
 *
 * The method has two distinct behaviours:
 * <ul>
 *   <li>If the byte immediately before the current buffer position is a comma (','), it is replaced
 *       with the closing‑array byte (']'). The buffer position is left unchanged.</li>
 *   <li>Otherwise the closing‑array byte is appended at the current position, advancing the position
 *       by one.</li>
 * </ul>
 *
 * This single test method exercises both branches by manipulating the internal {@code buffer}
 * directly via reflection.
 */
public class DirectJson_closeArray_6_SBTest {

    @Test
    public void testCloseArray() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a DirectJson instance whose internal ByteBuffer we can control.
        // --------------------------------------------------------------------
        DirectJson directJson = new DirectJson(); // default ctor – works for current Logback versions

        // Obtain the private 'buffer' field and make it accessible.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);

        // --------------------------------------------------------------------
        // Scenario 1: No preceding comma – the method should append ']'.
        // --------------------------------------------------------------------
        ByteBuffer buf1 = ByteBuffer.allocate(10);
        buf1.put((byte) 'a');               // buffer now contains: a
        // inject the prepared buffer into the DirectJson instance
        bufferField.set(directJson, buf1);

        // invoke the method under test
        directJson.closeArray();

        // Verify that a closing bracket was appended and the position advanced.
        assertEquals("Position should advance by one when no preceding comma",
                2, buf1.position());
        assertEquals("First byte must remain unchanged",
                (byte) 'a', buf1.get(0));
        assertEquals("Second byte must be the closing array character",
                (byte) ']', buf1.get(1));

        // --------------------------------------------------------------------
        // Scenario 2: Preceding comma – the method should replace ',' with ']'.
        // --------------------------------------------------------------------
        ByteBuffer buf2 = ByteBuffer.allocate(10);
        buf2.put((byte) 'a');               // a
        buf2.put((byte) ',');               // a,
        // inject the new buffer
        bufferField.set(directJson, buf2);

        // invoke the method under test again
        directJson.closeArray();

        // Verify that the comma was replaced and the position stayed the same.
        assertEquals("Position should stay unchanged when a preceding comma is replaced",
                2, buf2.position());
        assertEquals("First byte must remain unchanged",
                (byte) 'a', buf2.get(0));
        assertEquals("Comma should be replaced by the closing array character",
                (byte) ']', buf2.get(1));
    }
}
