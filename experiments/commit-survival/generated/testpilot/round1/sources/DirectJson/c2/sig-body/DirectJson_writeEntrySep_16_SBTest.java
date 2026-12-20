package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class DirectJson_writeEntrySep_16_SBTest {

    @Test
    public void testWriteEntrySep() throws Exception {
        // Create an instance of DirectJson (uses the default constructor)
        DirectJson directJson = new DirectJson();

        // Obtain the private ByteBuffer field named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer testBuffer = ByteBuffer.allocate(10);
        // Initialise the buffer with known values (e.g., all zeros)
        for (int i = 0; i < testBuffer.capacity(); i++) {
            testBuffer.put(i, (byte) 0);
        }
        // Set the buffer on the DirectJson instance
        bufferField.set(directJson, testBuffer);

        // Position the buffer at index 5 (so position-1 == 4)
        testBuffer.position(5);

        // Retrieve the private static ENTRY_SEP constant
        Field entrySepField = DirectJson.class.getDeclaredField("ENTRY_SEP");
        entrySepField.setAccessible(true);
        byte expectedSep = entrySepField.getByte(null); // static field, instance argument ignored

        // Invoke the method under test
        directJson.writeEntrySep();

        // Verify that the byte at position-1 (index 4) has been replaced with ENTRY_SEP
        byte actualSep = testBuffer.get(4);
        assertEquals("ENTRY_SEP should be written at buffer position-1", expectedSep, actualSep);
    }
}
