package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class DirectJson_writeEntrySep_16_SBTest {

    @Test
    public void testWriteEntrySep() throws Exception {
        // Prepare a buffer with known content and set its position
        ByteBuffer buffer = ByteBuffer.allocate(10);
        for (int i = 0; i < buffer.capacity(); i++) {
            buffer.put(i, (byte) 0);
        }
        // Position after the element that should receive the entry separator
        buffer.position(5);

        // Create the DirectJson instance using the prepared buffer
        DirectJson directJson = new DirectJson(buffer);

        // Obtain the ENTRY_SEP constant via reflection (it is private static final)
        Field entrySepField = DirectJson.class.getDeclaredField("ENTRY_SEP");
        entrySepField.setAccessible(true);
        byte entrySep = (Byte) entrySepField.get(null);

        // Invoke the method under test
        directJson.writeEntrySep();

        // Verify that the byte just before the current position was replaced with ENTRY_SEP
        assertEquals("ENTRY_SEP should be written at position-1", entrySep, buffer.get(4));

        // Ensure that the buffer's position has not been altered by the method
        assertEquals("Buffer position should remain unchanged", 5, buffer.position());
    }
}
