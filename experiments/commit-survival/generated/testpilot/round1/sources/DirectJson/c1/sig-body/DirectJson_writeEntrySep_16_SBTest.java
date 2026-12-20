package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_writeEntrySep_16_SBTest {

    @Test
    public void testWriteEntrySep() throws Exception {
        // Prepare a buffer with known content
        ByteBuffer buffer = ByteBuffer.allocate(10);
        buffer.put((byte) 'a');
        buffer.put((byte) 'b');
        buffer.put((byte) 'c'); // position will be 3 after this
        // Ensure the position is exactly after the last byte
        assertEquals(3, buffer.position());

        // Create DirectJson instance (using default constructor)
        DirectJson directJson = new DirectJson();

        // Inject the prepared buffer into the DirectJson instance via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, buffer);

        // Retrieve the ENTRY_SEP constant via reflection
        Field entrySepField = DirectJson.class.getDeclaredField("ENTRY_SEP");
        entrySepField.setAccessible(true);
        byte entrySep = entrySepField.getByte(null); // static field

        // Verify the byte before the separator is the original 'c'
        assertEquals((byte) 'c', buffer.get(2));

        // Invoke the method under test
        directJson.writeEntrySep();

        // After invocation, the byte at position-1 (index 2) should be ENTRY_SEP
        assertEquals(entrySep, buffer.get(2));

        // Position should remain unchanged
        assertEquals(3, buffer.position());
    }
}
