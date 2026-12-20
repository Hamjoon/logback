package ch.qos.logback.core.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DirectJson_writeRaw_7_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Create the object under test
        DirectJson dj = new DirectJson();

        // Use a real ByteBuffer instead of a mock
        ByteBuffer realBuffer = ByteBuffer.allocate(1024);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj, realBuffer);

        // Retrieve the byte constants used by DirectJson
        Field escField = DirectJson.class.getDeclaredField("ESCAPE");
        Field nlField = DirectJson.class.getDeclaredField("NEWLINE");
        Field lbField = DirectJson.class.getDeclaredField("LINEBREAK");
        Field tabField = DirectJson.class.getDeclaredField("TAB");
        escField.setAccessible(true);
        nlField.setAccessible(true);
        lbField.setAccessible(true);
        tabField.setAccessible(true);
        byte ESCAPE = escField.getByte(dj);
        byte NEWLINE = nlField.getByte(dj);
        byte LINEBREAK = lbField.getByte(dj);
        byte TAB = tabField.getByte(dj);

        // Build a string that exercises all branches:
        //   backslash, newline, carriage return, tab,
        //   a non‑ASCII character (©, U+00A9),
        //   a normal ASCII character ('A'),
        //   a control character (0x01) which should be ignored.
        String testStr = "\\\n\r\t\u00A9A\u0001";

        // Invoke the method under test
        dj.writeRaw(testStr);

        // Prepare the expected byte sequence
        List<Byte> expectedList = new ArrayList<>();
        expectedList.add(ESCAPE);          // backslash
        expectedList.add(NEWLINE);         // newline
        expectedList.add(LINEBREAK);       // carriage return
        expectedList.add(TAB);             // tab
        // © (U+00A9) -> UTF‑8 bytes
        byte[] copyrightBytes = "\u00A9".getBytes(StandardCharsets.UTF_8);
        for (byte b : copyrightBytes) {
            expectedList.add(b);
        }
        expectedList.add((byte) 'A');      // 'A'
        // control character 0x01 is ignored

        byte[] expected = new byte[expectedList.size()];
        for (int i = 0; i < expectedList.size(); i++) {
            expected[i] = expectedList.get(i);
        }

        // Read the actual bytes from the buffer
        realBuffer.flip();
        byte[] actual = new byte[realBuffer.remaining()];
        realBuffer.get(actual);

        // Verify the output matches the expectation
        assertArrayEquals("The bytes written to the buffer are not as expected", expected, actual);
    }
}
