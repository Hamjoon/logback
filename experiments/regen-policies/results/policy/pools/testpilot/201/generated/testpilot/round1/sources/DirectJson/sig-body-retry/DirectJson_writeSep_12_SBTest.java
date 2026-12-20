package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_writeSep_12_SBTest {

    @Test
    public void testWriteSep() throws Exception {
        // Arrange: create a buffer and a DirectJson instance that uses it
        ByteBuffer buffer = ByteBuffer.allocate(10);
        DirectJson directJson = new DirectJson(); // DirectJson has a no‑arg constructor

        // Inject the buffer into the DirectJson instance via reflection
        Field bufField = DirectJson.class.getDeclaredField("buf"); // the internal ByteBuffer field
        bufField.setAccessible(true);
        bufField.set(directJson, buffer);

        // Obtain the expected separator byte (KV_SEP) via reflection
        Field kvSepField = DirectJson.class.getDeclaredField("KV_SEP");
        kvSepField.setAccessible(true);
        byte expectedSep = kvSepField.getByte(null);

        // Act: invoke the method under test
        directJson.writeSep();

        // Assert: one byte should have been written and it must be the separator
        assertEquals("Buffer position should be 1 after writeSep()", 1, buffer.position());
        assertEquals("First byte in buffer should be the KV separator", expectedSep, buffer.get(0));
    }
}
