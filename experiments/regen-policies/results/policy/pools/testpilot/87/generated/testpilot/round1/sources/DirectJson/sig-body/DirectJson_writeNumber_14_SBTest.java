package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#writeNumber(long)}.
 */
public class DirectJson_writeNumber_14_SBTest {

    @Test
    public void testWriteNumber() throws Exception {
        // Create an instance of DirectJson (uses the default constructor)
        DirectJson directJson = new DirectJson();

        // Access the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // -----------------------------------------------------------------
        // Test a non‑zero number (e.g., 12345)
        // -----------------------------------------------------------------
        buffer.clear();                     // reset position/limit
        directJson.writeNumber(12345L);      // invoke the method under test

        // Expected length: 5 digits + 1 KV separator
        assertEquals("Position after writing 12345", 6, buffer.position());

        // Verify each digit
        byte[] expectedDigits = new byte[]{'1', '2', '3', '4', '5'};
        for (int i = 0; i < expectedDigits.length; i++) {
            assertEquals("Digit at index " + i, expectedDigits[i], buffer.get(i));
        }

        // Verify the KV separator byte
        Field kvSepField = DirectJson.class.getDeclaredField("KV_SEP");
        kvSepField.setAccessible(true);
        byte kvSep = kvSepField.getByte(null); // static field
        assertEquals("KV separator after number", kvSep, buffer.get(5));

        // -----------------------------------------------------------------
        // Test the special case of zero
        // -----------------------------------------------------------------
        buffer.clear();
        directJson.writeNumber(0L);

        // Expected length: 1 digit ('0') + 1 KV separator
        assertEquals("Position after writing 0", 2, buffer.position());
        assertEquals("Zero digit", (byte) '0', buffer.get(0));
        assertEquals("KV separator after zero", kvSep, buffer.get(1));
    }
}
