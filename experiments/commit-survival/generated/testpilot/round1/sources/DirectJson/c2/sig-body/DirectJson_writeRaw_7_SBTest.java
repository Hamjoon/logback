package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code DirectJson#writeRaw(String)} method.
 */
public class DirectJson_writeRaw_7_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Create the DirectJson instance.
        DirectJson dj = new DirectJson();

        // --------------------------------------------------------------------
        // Prepare a writable ByteBuffer and inject it into the DirectJson instance.
        // --------------------------------------------------------------------
        ByteBuffer buffer = ByteBuffer.allocate(256);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj, buffer);

        // --------------------------------------------------------------------
        // Retrieve the private byte constants used for escaping.
        // --------------------------------------------------------------------
        Field escField = DirectJson.class.getDeclaredField("ESCAPE");
        Field nlField  = DirectJson.class.getDeclaredField("NEWLINE");
        Field lbField  = DirectJson.class.getDeclaredField("LINEBREAK");
        Field tabField = DirectJson.class.getDeclaredField("TAB");
        escField.setAccessible(true);
        nlField.setAccessible(true);
        lbField.setAccessible(true);
        tabField.setAccessible(true);
        byte ESCAPE   = escField.getByte(null);
        byte NEWLINE  = nlField.getByte(null);
        byte LINEBREAK= lbField.getByte(null);
        byte TAB      = tabField.getByte(null);

        // --------------------------------------------------------------------
        // Build a test string that exercises every branch of writeRaw.
        // --------------------------------------------------------------------
        //   1. Backslash   -> ESCAPE
        //   2. Newline     -> NEWLINE
        //   3. Carriage‑return -> LINEBREAK
        //   4. Tab         -> TAB
        //   5. Unicode char (é) -> UTF‑8 bytes
        //   6. Normal ASCII 'A' -> byte value of 'A'
        //   7. Control char (U+0001) -> ignored
        String test = "\\\n\r\téA\u0001";

        // --------------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------------
        dj.writeRaw(test);

        // --------------------------------------------------------------------
        // Extract the bytes that were written to the buffer.
        // --------------------------------------------------------------------
        buffer.flip();
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);

        // --------------------------------------------------------------------
        // Build the expected byte sequence.
        // --------------------------------------------------------------------
        ByteArrayOutputStream expectedOut = new ByteArrayOutputStream();
        expectedOut.write(ESCAPE);
        expectedOut.write(NEWLINE);
        expectedOut.write(LINEBREAK);
        expectedOut.write(TAB);
        expectedOut.write("é".getBytes(StandardCharsets.UTF_8));
        expectedOut.write((byte) 'A'); // 'A' = 0x41
        byte[] expected = expectedOut.toByteArray();

        // --------------------------------------------------------------------
        // Verify that the actual output matches the expectation.
        // --------------------------------------------------------------------
        assertArrayEquals("writeRaw should encode special and Unicode characters correctly",
                expected, actual);
    }
}
