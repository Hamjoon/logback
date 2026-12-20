package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

public class DirectJson_writeRaw_7_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Arrange: create DirectJson instance and test input containing all relevant cases
        DirectJson dj = new DirectJson();
        String input = "\\\n\r\t\u00A9A\u0001B"; // backslash, newline, carriage‑return, tab, ©, 'A', control char, 'B'

        // Act: invoke the method under test
        dj.writeRaw(input);

        // Retrieve the private buffer field via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        Object bufferObj = bufferField.get(dj);

        byte[] actual;
        if (bufferObj instanceof ByteArrayOutputStream) {
            actual = ((ByteArrayOutputStream) bufferObj).toByteArray();
        } else if (bufferObj instanceof ByteBuffer) {
            ByteBuffer bb = (ByteBuffer) bufferObj;
            // Ensure we read from the beginning of the buffer
            bb.flip();
            actual = new byte[bb.remaining()];
            bb.get(actual);
        } else {
            throw new IllegalStateException("Unsupported buffer type: " + bufferObj.getClass());
        }

        // Build the expected byte array according to DirectJson's escaping rules:
        // - Backslash, newline, carriage‑return and tab are escaped as \"\\\", \"\\n\", \"\\r\", \"\\t\"
        // - © (U+00A9) is written in UTF‑8 (0xC2 0xA9)
        // - Control characters (e.g. 0x01) are ignored
        // Resulting byte sequence:
        //   "\\"  -> 0x5C 0x5C
        //   "\n"  -> 0x5C 0x6E
        //   "\r"  -> 0x5C 0x72
        //   "\t"  -> 0x5C 0x74
        //   ©    -> 0xC2 0xA9
        //   'A'  -> 0x41
        //   'B'  -> 0x42
        byte[] expected = new byte[] {
                (byte) '\\', (byte) '\\',   // escaped backslash
                (byte) '\\', (byte) 'n',    // escaped newline
                (byte) '\\', (byte) 'r',    // escaped carriage‑return
                (byte) '\\', (byte) 't',    // escaped tab
                (byte) 0xC2, (byte) 0xA9,  // © in UTF‑8
                (byte) 'A',
                (byte) 'B'
        };

        // Assert: the actual bytes match the expected sequence
        assertArrayEquals(
                "DirectJson.writeRaw should encode special characters and Unicode according to its escaping rules",
                expected,
                actual);
    }
}
