package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code DirectJson#writeNumber(double)} method.
 *
 * The test verifies that the numeric representation written to the internal
 * buffer matches the expected string (including the decimal point and
 * fractional digits) and that exactly one separator character (the KV_SEP
 * constant) follows the number.
 */
public class DirectJson_writeNumber_15_SBTest {

    @Test
    public void testWriteNumber() throws Exception {
        // Create an instance of DirectJson (uses the default constructor).
        DirectJson directJson = new DirectJson();

        // Access the private ByteBuffer field named "buffer".
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Ensure the buffer is in a clean state before invoking the method.
        buffer.clear();

        // The value we want to write.
        double value = 123.45;

        // Invoke the method under test.
        directJson.writeNumber(value);

        // Capture the bytes that have been written.
        int writtenLength = buffer.position();
        byte[] writtenBytes = new byte[writtenLength];
        buffer.flip();                     // limit = position, position = 0
        buffer.get(writtenBytes);          // read the bytes

        // Convert the bytes to a String using US‑ASCII (the implementation writes ASCII digits).
        String output = new String(writtenBytes, StandardCharsets.US_ASCII);

        // Expected numeric representation (without the trailing KV_SEP).
        String expectedNumber = "123.45";

        // 1. The output must start with the expected numeric string.
        assertThat(output, Matchers.startsWith(expectedNumber));

        // 2. Exactly one extra character (the KV_SEP) must follow the number.
        assertEquals("The output should consist of the number plus a single separator",
                expectedNumber.length() + 1, output.length());

        // 3. The separator character should not be a digit or a dot.
        char separator = output.charAt(expectedNumber.length());
        assertFalse("Separator should not be a digit", Character.isDigit(separator));
        assertFalse("Separator should not be a dot", separator == '.');
    }
}
