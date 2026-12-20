package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_writeRaw_8_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Arrange: create a DirectJson instance (uses default constructor)
        DirectJson directJson = new DirectJson();

        // Act: write a normal ASCII character and a non‑ASCII character
        directJson.writeRaw('A');          // 0x41
        directJson.writeRaw('\u1234');    // low byte 0x34 should be stored

        // Use reflection to obtain the package‑private ByteBuffer named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // The buffer should now contain two bytes, and its position should be 2
        assertEquals("Buffer position after two writes", 2, buffer.position());

        // Prepare the buffer for reading
        buffer.flip();

        // Assert: the first byte is the ASCII value of 'A'
        byte first = buffer.get();
        assertEquals("First byte should be ASCII 'A'", (byte) 'A', first);

        // Assert: the second byte is the low‑order byte of '\u1234' (0x34)
        byte second = buffer.get();
        assertEquals("Second byte should be low byte of '\\u1234'", (byte) 0x34, second);
    }
}
