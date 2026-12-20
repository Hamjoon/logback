package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#writeEntrySep()}.
 */
public class DirectJson_writeEntrySep_16_SBTest {

    @Test
    public void testWriteEntrySep() throws Exception {
        // Create an instance of DirectJson
        DirectJson directJson = new DirectJson();

        // Access the private 'buffer' field
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);

        // Prepare a ByteBuffer with known content
        ByteBuffer testBuffer = ByteBuffer.allocate(10);
        // Fill the buffer with a known pattern (e.g., 0x00)
        for (int i = 0; i < testBuffer.capacity(); i++) {
            testBuffer.put(i, (byte) 0x00);
        }
        // Simulate that the writer has just written a value and the position is after it
        // We'll set the position to 5, meaning the last written byte is at index 4
        testBuffer.position(5);
        // Put a placeholder byte at index 4 (the byte that should be replaced by ENTRY_SEP)
        testBuffer.put(4, (byte) 0x7F); // arbitrary non‑separator value

        // Inject the prepared buffer into the DirectJson instance
        bufferField.set(directJson, testBuffer);

        // Access the private static final ENTRY_SEP field
        Field entrySepField = DirectJson.class.getDeclaredField("ENTRY_SEP");
        entrySepField.setAccessible(true);
        byte expectedSep = entrySepField.getByte(null); // static field, instance argument ignored

        // Call the method under test
        directJson.writeEntrySep();

        // Verify that the byte at position-1 (index 4) has been replaced with ENTRY_SEP
        byte actual = testBuffer.get(4);
        assertEquals("The entry separator byte should be written at buffer position-1",
                     expectedSep, actual);

        // Verify that other bytes remain unchanged (e.g., index 0)
        assertEquals("Unrelated buffer content must stay unchanged",
                     (byte) 0x00, testBuffer.get(0));
    }
}
