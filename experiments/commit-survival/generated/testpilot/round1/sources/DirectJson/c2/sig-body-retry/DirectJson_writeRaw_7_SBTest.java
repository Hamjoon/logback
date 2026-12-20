package ch.qos.logback.core.util;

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
        // --------------------------------------------------------------------
        // Create the DirectJson instance.
        // --------------------------------------------------------------------
        DirectJson dj = new DirectJson();

        // --------------------------------------------------------------------
        // Prepare a writable ByteBuffer and inject it into the DirectJson instance.
        // --------------------------------------------------------------------
        ByteBuffer buffer = ByteBuffer.allocate(256);
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj, buffer);

        // --------------------------------------------------------------------
        // Define the byte constants that DirectJson uses for escaping.
        // These values are the same as the ones used inside DirectJson:
        //   ESCAPE   = '\\'
        //   NEWLINE  = 'n'
        //   LINEBREAK= 'r'
        //   TAB      = 't'
        // --------------------------------------------------------------------
        final byte ESCAPE    = (byte) '\\';
        final byte NEWLINE   = (byte) 'n';
        final byte LINEBREAK = (byte) 'r';
        final byte TAB       = (byte) 't';

        // --------------------------------------------------------------------
        // Build a test string that exercises every branch of writeRaw.
        // --------------------------------------------------------------------
        //   1. Backslash   -> ESCAPE
        //   2. Newline     -> NEWLINE
        //   3. Carriage‑return -> LINEBREAK
        //   4. Tab         -> TAB
        //   5. Unicode char (é) -> UTF‑8 bytes
        //   6. Normal ASCII 'A' -> byte value of 'A'
        //   7. Control char (U+0001) -> ignored by writeRaw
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
        expectedOut.write(ESCAPE);                     // backslash
        expectedOut.write(NEWLINE);                    // newline -> 'n'
        expectedOut.write(LINEBREAK);                  // carriage‑return -> 'r'
        expectedOut.write(TAB);                        // tab -> 't'
        expectedOut.write("é".getBytes(StandardCharsets.UTF_8)); // Unicode char
        expectedOut.write((byte) 'A');                 // normal ASCII
        // Note: the control character U+0001 is ignored by writeRaw, so nothing is added.
        byte[] expected = expectedOut.toByteArray();

        // --------------------------------------------------------------------
        // Verify that the actual output matches the expectation.
        // --------------------------------------------------------------------
        assertArrayEquals(
                "writeRaw should encode special and Unicode characters correctly",
                expected,
                actual);
    }
}
