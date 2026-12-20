package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_closeArray_6_SBTest {

    @Test
    public void testCloseArray() throws Exception {
        // Obtain the private static CLOSE_ARR constant (']' as a byte)
        Field closeArrField = DirectJson.class.getDeclaredField("CLOSE_ARR");
        closeArrField.setAccessible(true);
        byte CLOSE_ARR = (Byte) closeArrField.get(null);

        // ---------- Scenario 1: previous char is ',' ----------
        DirectJson djComma = new DirectJson(); // assume a no‑arg constructor exists
        ByteBuffer bufferComma = ByteBuffer.allocate(10);
        // Simulate writing "a," into the buffer
        bufferComma.put((byte) 'a');
        bufferComma.put((byte) ',');
        // Position is now 2 (right after the comma)
        // Inject the prepared buffer into DirectJson
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(djComma, bufferComma);

        // Invoke closeArray()
        djComma.closeArray();

        // After closeArray the comma should be replaced by ']'
        assertEquals('a', bufferComma.get(0));
        assertEquals(CLOSE_ARR, bufferComma.get(1));
        // Position should remain unchanged (still 2) because we replaced the byte
        assertEquals(2, bufferComma.position());

        // ---------- Scenario 2: previous char is NOT ',' ----------
        DirectJson djNoComma = new DirectJson(); // new instance for isolation
        ByteBuffer bufferNoComma = ByteBuffer.allocate(10);
        // Simulate writing "a" into the buffer
        bufferNoComma.put((byte) 'a');
        // Position is now 1 (right after 'a')
        // Inject the prepared buffer into DirectJson
        bufferField.set(djNoComma, bufferNoComma);

        // Invoke closeArray()
        djNoComma.closeArray();

        // After closeArray the ']' should be appended at index 1
        assertEquals('a', bufferNoComma.get(0));
        assertEquals(CLOSE_ARR, bufferNoComma.get(1));
        // Position should have advanced by one (now 2)
        assertEquals(2, bufferNoComma.position());
    }
}
