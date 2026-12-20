package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class DirectJson_writeRaw_7_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Create the object under test
        DirectJson dj = new DirectJson();

        // Use a real ByteBuffer (large enough for the test data)
        ByteBuffer realBuffer = ByteBuffer.allocate(64);
        // Inject the real buffer via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj, realBuffer);

        // Retrieve the constant byte values used by DirectJson
        Field escField = DirectJson.class.getDeclaredField("ESCAPE");
        escField.setAccessible(true);
        byte ESCAPE = (Byte) escField.get(null);

        Field nlField = DirectJson.class.getDeclaredField("NEWLINE");
        nlField.setAccessible(true);
        byte NEWLINE = (Byte) nlField.get(null);

        Field lbField = DirectJson.class.getDeclaredField("LINEBREAK");
        lbField.setAccessible(true);
        byte LINEBREAK = (Byte) lbField.get(null);

        Field tabField = DirectJson.class.getDeclaredField("TAB");
        tabField.setAccessible(true);
        byte TAB = (Byte) tabField.get(null);

        // Build a test string containing all relevant cases
        //   \\  -> ESCAPE
        //   \n  -> NEWLINE
        //   \r  -> LINEBREAK
        //   \t  -> TAB
        //   ©   -> UTF‑8 bytes (0xC2 0xA9)
        //   A   -> plain ASCII > 0x1F
        //   \u0001 -> control char (should be ignored)
        //   B   -> plain ASCII > 0x1F
        String testStr = "\\\n\r\t\u00A9A\u0001B";

        // Execute the method under test
        dj.writeRaw(testStr);

        // Prepare the expected byte sequence
        byte[] copyrightBytes = "\u00A9".getBytes(StandardCharsets.UTF_8);
        byte[] expected = new byte[4 + copyrightBytes.length + 2];
        int pos = 0;
        expected[pos++] = ESCAPE;      // backslash
        expected[pos++] = NEWLINE;     // newline
        expected[pos++] = LINEBREAK;   // carriage return
        expected[pos++] = TAB;         // tab
        System.arraycopy(copyrightBytes, 0, expected, pos, copyrightBytes.length);
        pos += copyrightBytes.length;
        expected[pos++] = (byte) 'A';   // A
        // control character \u0001 is ignored – no byte added
        expected[pos++] = (byte) 'B';   // B

        // Extract the actual bytes written to the buffer
        realBuffer.flip(); // prepare for reading
        byte[] actual = new byte[realBuffer.remaining()];
        realBuffer.get(actual);

        // Verify the content matches exactly
        assertArrayEquals("The bytes written to the buffer are not as expected", expected, actual);
    }
}
