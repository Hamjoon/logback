package ch.qos.logback.core.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.ByteBuffer;

import static org.junit.Assert.*;

public class DirectJson_writeEntrySep_16_SBTest {

    @Test
    public void testWriteEntrySep() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a ByteBuffer with known content and set its position
        // ------------------------------------------------------------
        ByteBuffer buffer = ByteBuffer.allocate(10);
        for (int i = 0; i < buffer.capacity(); i++) {
            buffer.put(i, (byte) 0);
        }
        // Position after the element that should receive the entry separator
        buffer.position(5);

        // ------------------------------------------------------------
        // 2. Create a DirectJson instance using the no‑arg constructor
        // ------------------------------------------------------------
        DirectJson directJson = new DirectJson();

        // ------------------------------------------------------------
        // 3. Inject our prepared buffer into the DirectJson instance
        //    (the internal field is private; we locate it reflectively)
        // ------------------------------------------------------------
        Field bufferField = null;
        for (Field f : DirectJson.class.getDeclaredFields()) {
            if (ByteBuffer.class.isAssignableFrom(f.getType())) {
                bufferField = f;
                break;
            }
        }
        assertNotNull("DirectJson should contain a ByteBuffer field", bufferField);
        bufferField.setAccessible(true);
        bufferField.set(directJson, buffer);

        // ------------------------------------------------------------
        // 4. Obtain the ENTRY_SEP constant via reflection (private static final)
        // ------------------------------------------------------------
        Field entrySepField = DirectJson.class.getDeclaredField("ENTRY_SEP");
        entrySepField.setAccessible(true);
        byte entrySep = (Byte) entrySepField.get(null);

        // ------------------------------------------------------------
        // 5. Invoke the method under test
        // ------------------------------------------------------------
        directJson.writeEntrySep();

        // ------------------------------------------------------------
        // 6. Verify that the byte just before the current position was
        //    replaced with ENTRY_SEP and that the buffer position is unchanged
        // ------------------------------------------------------------
        assertEquals("ENTRY_SEP should be written at position-1", entrySep, buffer.get(4));
        assertEquals("Buffer position should remain unchanged", 5, buffer.position());
    }
}
