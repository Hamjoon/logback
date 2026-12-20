package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

public class DirectJson_writeQuote_10_SBTest {

    @Test
    public void testWriteQuote() throws Exception {
        // create a DirectJson using the no‑arg constructor (the class does not expose a size‑based ctor)
        DirectJson json = new DirectJson();

        // obtain the private ByteBuffer field via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(json);

        // initially the buffer should be empty
        assertEquals("Buffer should start with position 0", 0, buffer.position());

        // invoke the method under test
        json.writeQuote();

        // after writing a quote the position must have advanced by one
        assertEquals("Buffer position should be 1 after writeQuote()", 1, buffer.position());

        // flip the buffer to read from the beginning
        buffer.flip();
        byte writtenByte = buffer.get();

        // the written byte must be the double‑quote character (ASCII 34)
        assertEquals("The byte written should be a double‑quote", (byte) '"', writtenByte);
    }
}
