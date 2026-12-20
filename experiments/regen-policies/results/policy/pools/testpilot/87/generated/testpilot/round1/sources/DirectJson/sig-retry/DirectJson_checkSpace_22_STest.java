package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#checkSpace(int)}.
 */
public class DirectJson_checkSpace_22_STest {

    @Test
    public void testCheckSpace() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: buffer is too small – checkSpace must enlarge it.
        // -----------------------------------------------------------------
        DirectJson dj = new DirectJson();               // use default constructor
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        Field posField    = DirectJson.class.getDeclaredField("pos");
        bufferField.setAccessible(true);
        posField.setAccessible(true);

        // force a situation where only 1 byte is left but we need 2 bytes
        bufferField.set(dj, new byte[4]);               // explicit buffer of length 4
        posField.setInt(dj, 3);                         // current write position = 3
        byte[] before = (byte[]) bufferField.get(dj);
        before[0] = 0x5A;                               // put a sentinel value to verify copy‑preserve

        dj.checkSpace(2);                               // request 2 more bytes (needs total >=5)

        byte[] after = (byte[]) bufferField.get(dj);
        assertTrue("Buffer should have grown to accommodate the request", after.length >= 5);
        assertEquals("Existing data must be preserved after growth", (byte) 0x5A, after[0]);

        // -----------------------------------------------------------------
        // Scenario 2: buffer already has enough space – no reallocation.
        // -----------------------------------------------------------------
        DirectJson dj2 = new DirectJson();              // use default constructor
        // initialise buffer to a known size
        bufferField.set(dj2, new byte[10]);
        // set position to 2, request 5 bytes (enough space, because 10-2 >=5)
        posField.setInt(dj2, 2);
        byte[] originalBuffer = (byte[]) bufferField.get(dj2);
        originalBuffer[0] = 0x7F;                       // another sentinel

        dj2.checkSpace(5);

        byte[] stillSame = (byte[]) bufferField.get(dj2);
        assertSame("Buffer should not be replaced when there is sufficient space", originalBuffer, stillSame);
        assertEquals("Sentinel value must remain unchanged", (byte) 0x7F, stillSame[0]);
    }
}
