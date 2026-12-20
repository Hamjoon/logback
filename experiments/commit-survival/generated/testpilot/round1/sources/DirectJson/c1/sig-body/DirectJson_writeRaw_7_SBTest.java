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

        // Build the expected byte array according to the implementation contract
        // ESCAPE = '\\' (0x5C), NEWLINE = '\n' (0x0A), LINEBREAK = '\r' (0x0D), TAB = '\t' (0x09)
        // © (U+00A9) in UTF‑8 = 0xC2 0xA9
        // 'A' = 0x41, 'B' = 0x42, control char 0x01 is ignored
        byte[] expected = new byte[] {
                (byte) '\\',          // ESCAPE
                (byte) '\n',          // NEWLINE
                (byte) '\r',          // LINEBREAK
                (byte) '\t',          // TAB
                (byte) 0xC2, (byte) 0xA9, // © UTF‑8
                (byte) 'A',
                (byte) 'B'
        };

        // Assert: the actual bytes match the expected sequence
        assertArrayEquals("DirectJson.writeRaw should encode special characters and Unicode correctly",
                expected, actual);
    }
}
