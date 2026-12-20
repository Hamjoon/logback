package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#writeNumber(double)}.
 */
public class DirectJson_writeNumber_15_SBTest {

    @Test
    public void testWriteNumber() throws Exception {
        // Prepare a DirectJson instance with a controllable buffer.
        DirectJson dj = new DirectJson(); // assume a public no‑arg constructor exists
        ByteBuffer buffer = ByteBuffer.allocate(64);
        // inject the buffer via reflection (the field is private in the real class)
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj, buffer);
        // reset position to start
        buffer.clear();

        // ---- Test a number with a fractional part ----
        double valueWithFraction = 123.45;
        dj.writeNumber(valueWithFraction);

        // capture the bytes written (including the trailing KV_SEP)
        int written = buffer.position();
        byte[] outBytes = new byte[written];
        buffer.flip(); // position -> 0, limit -> written
        buffer.get(outBytes);
        String outString = new String(outBytes, StandardCharsets.UTF_8);

        // obtain the KV_SEP constant (static final byte) via reflection
        Field kvSepField = DirectJson.class.getDeclaredField("KV_SEP");
        kvSepField.setAccessible(true);
        byte kvSep = (byte) kvSepField.get(null);
        String kvSepStr = new String(new byte[]{kvSep}, StandardCharsets.UTF_8);

        // The output should start with the textual representation of the number
        assertTrue("Output should start with 123.45", outString.startsWith("123.45"));
        // and should end with the KV_SEP character
        assertTrue("Output should end with KV_SEP", outString.endsWith(kvSepStr));

        // ---- Test a whole number (no fractional part) ----
        buffer.clear(); // reuse the same buffer
        double wholeNumber = 100.0;
        dj.writeNumber(wholeNumber);

        written = buffer.position();
        outBytes = new byte[written];
        buffer.flip();
        buffer.get(outBytes);
        outString = new String(outBytes, StandardCharsets.UTF_8);

        // Verify the output still ends with KV_SEP
        assertTrue("Output should end with KV_SEP", outString.endsWith(kvSepStr));

        // Strip the KV_SEP to obtain the numeric text
        String numericPart = outString.endsWith(kvSepStr)
                ? outString.substring(0, outString.length() - kvSepStr.length())
                : outString;

        // The numeric part should start with "100"
        assertTrue("Numeric part should start with 100", numericPart.startsWith("100"));

        // Parse the numeric part and compare with the expected double value
        double parsed = Double.parseDouble(numericPart);
        assertEquals("Parsed number should equal the whole number", wholeNumber, parsed, 0.0);
    }
}
