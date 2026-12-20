package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Tests for {@link DirectJson#writeSep()}.
 */
public class DirectJson_writeSep_12_SBTest {

    @Test
    public void testWriteSep() throws Exception {
        // create a DirectJson using the no‑arg constructor
        DirectJson directJson = new DirectJson();

        // obtain the private ByteBuffer field and replace it with a small buffer
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer smallBuffer = ByteBuffer.allocate(10);
        bufferField.set(directJson, smallBuffer);

        // buffer should be empty before the call
        assertEquals("Buffer should be empty before writeSep()", 0, smallBuffer.position());

        // invoke the method under test
        directJson.writeSep();

        // obtain the expected separator byte array (KV_SEP)
        Field kvSepField = DirectJson.class.getDeclaredField("KV_SEP");
        kvSepField.setAccessible(true);
        byte[] expectedSep = (byte[]) kvSepField.get(null);

        // after writeSep() the buffer position must equal the length of KV_SEP
        assertEquals("Buffer position should match separator length",
                expectedSep.length, smallBuffer.position());

        // read back what was written
        smallBuffer.flip();
        byte[] actual = new byte[smallBuffer.remaining()];
        smallBuffer.get(actual);

        // verify the written bytes are exactly the separator
        assertArrayEquals("Separator bytes written incorrectly", expectedSep, actual);
    }
}
