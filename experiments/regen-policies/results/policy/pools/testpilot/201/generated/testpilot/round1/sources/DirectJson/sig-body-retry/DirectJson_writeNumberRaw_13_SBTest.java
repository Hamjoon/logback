package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#writeNumberRaw(long)}.
 */
public class DirectJson_writeNumberRaw_13_SBTest {

    @Test
    public void testWriteNumberRaw() throws Exception {
        // --- Test writing zero -------------------------------------------------
        DirectJson djZero = new DirectJson(); // use the no‑arg constructor
        // invoke the method under test
        djZero.writeNumberRaw(0L);

        // access the private ByteBuffer field via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer bufferZero = (ByteBuffer) bufferField.get(djZero);

        // verify position advanced by one byte
        assertEquals("Position after writing 0 should be 1", 1, bufferZero.position());

        // verify the written byte is the ASCII character '0'
        byte b0 = bufferZero.get(0);
        assertEquals("Byte written for 0 should be ASCII '0'", (byte) '0', b0);

        // also verify the whole content as a string
        String s0 = new String(new byte[]{b0}, StandardCharsets.US_ASCII);
        assertEquals("String representation for 0", "0", s0);

        // --- Test writing a multi‑digit positive number ------------------------
        DirectJson djNumber = new DirectJson(); // use the no‑arg constructor
        long testValue = 9876543210L; // 10 digits
        djNumber.writeNumberRaw(testValue);

        ByteBuffer bufferNumber = (ByteBuffer) bufferField.get(djNumber);
        int expectedDigits = 10; // number of decimal digits in testValue
        assertEquals("Position after writing 9876543210 should be 10",
                expectedDigits, bufferNumber.position());

        // extract the written bytes
        byte[] bytes = new byte[expectedDigits];
        for (int i = 0; i < expectedDigits; i++) {
            bytes[i] = bufferNumber.get(i);
        }
        String written = new String(bytes, StandardCharsets.US_ASCII);
        assertEquals("Written decimal representation should match the input value",
                Long.toString(testValue), written);
    }
}
