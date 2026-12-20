package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DirectJson_checkSpace_22_STest {

    @Test
    public void testCheckSpace() throws Exception {
        // Create instance
        DirectJson dj = new DirectJson();

        // Access private fields
        Field bufField = DirectJson.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        Field posField = DirectJson.class.getDeclaredField("pos");
        posField.setAccessible(true);

        // Initialise a tiny buffer and set position near its end
        char[] tinyBuf = new char[10];
        // Fill with recognizable data
        for (int i = 0; i < tinyBuf.length; i++) {
            tinyBuf[i] = (char) ('a' + i);
        }
        bufField.set(dj, tinyBuf);
        posField.setInt(dj, 8); // only 2 chars left

        // ---- Scenario 1: request fits, buffer should stay the same ----
        dj.checkSpace(1); // 8 + 1 = 9 < 10, no resize expected
        char[] afterFitBuf = (char[]) bufField.get(dj);
        assertSame("Buffer should not be resized when space is sufficient", tinyBuf, afterFitBuf);
        assertEquals("Position should remain unchanged after checkSpace", 8, posField.getInt(dj));

        // ---- Scenario 2: request exceeds current capacity, buffer must grow ----
        dj.checkSpace(5); // 8 + 5 = 13 > 10, trigger resize
        char[] afterResizeBuf = (char[]) bufField.get(dj);
        assertNotSame("Buffer should be resized when space is insufficient", tinyBuf, afterResizeBuf);
        assertTrue("Resized buffer must be large enough for the requested space",
                afterResizeBuf.length >= 13);

        // Verify that previously written data is preserved after resize
        for (int i = 0; i < 8; i++) {
            assertEquals("Data should be preserved after resize at index " + i,
                    (char) ('a' + i), afterResizeBuf[i]);
        }
    }
}
