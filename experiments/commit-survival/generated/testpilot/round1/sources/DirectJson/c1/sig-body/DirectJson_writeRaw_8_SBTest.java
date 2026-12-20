package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#writeRaw(char)}.
 */
public class DirectJson_writeRaw_8_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // DirectJson does not expose its buffer, so we create an instance with a known capacity
        // and later inspect the private ByteBuffer via reflection.
        DirectJson directJson = new DirectJson(16); // 16‑byte buffer is more than enough

        // Write a character and verify that the underlying buffer contains the expected byte.
        char testChar = 'Z';
        directJson.writeRaw(testChar);

        // Access the private 'buffer' field.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // The buffer's position should have advanced by one.
        assertEquals("Buffer position should be 1 after writing one char", 1, buffer.position());

        // The first byte in the buffer should be the low‑order byte of the character.
        byte expectedByte = (byte) testChar;
        byte actualByte = buffer.get(0);
        assertEquals("Byte written to buffer does not match the character cast to byte", expectedByte, actualByte);
    }
}
