package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#writeNumber(long)}.
 * The test verifies that the method writes the correct decimal
 * representation of the supplied long value into the internal buffer,
 * advances the buffer position appropriately and appends the KV separator.
 */
public class DirectJson_writeNumber_14_SBTest {

    @Test
    public void testWriteNumber() throws Exception {
        // ----- test with the value 0 -----
        DirectJson djZero = new DirectJson();          // use no‑arg constructor
        djZero.writeNumber(0L);

        ByteBuffer bufZero = (ByteBuffer) getPrivateField(djZero, "buffer");
        byte kvSepZero = (Byte) getPrivateField(djZero, "KV_SEP");

        // Expected: one digit ('0') + KV separator
        assertEquals("Position after writing 0 should be 2", 2, bufZero.position());
        assertEquals("First byte should be character '0'", (byte) '0', bufZero.get(0));
        assertEquals("Second byte should be the KV separator", kvSepZero, bufZero.get(1));

        // ----- test with a multi‑digit value -----
        DirectJson djMulti = new DirectJson();         // use no‑arg constructor
        long value = 12345L;
        djMulti.writeNumber(value);

        ByteBuffer bufMulti = (ByteBuffer) getPrivateField(djMulti, "buffer");
        byte kvSepMulti = (Byte) getPrivateField(djMulti, "KV_SEP");

        // Expected: 5 digits + KV separator = 6 bytes total
        assertEquals("Position after writing 12345 should be 6", 6, bufMulti.position());

        // Verify each digit
        String expectedDigits = Long.toString(value);
        for (int i = 0; i < expectedDigits.length(); i++) {
            assertEquals(
                "Digit at index " + i + " should match",
                (byte) expectedDigits.charAt(i),
                bufMulti.get(i)
            );
        }

        // Verify the KV separator follows the digits
        assertEquals(
            "Byte after the digits should be the KV separator",
            kvSepMulti,
            bufMulti.get(expectedDigits.length())
        );
    }

    /**
     * Helper that uses reflection to obtain a private field value.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
