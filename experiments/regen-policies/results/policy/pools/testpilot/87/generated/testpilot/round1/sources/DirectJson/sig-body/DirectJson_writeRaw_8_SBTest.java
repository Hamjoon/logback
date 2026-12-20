package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#writeRaw(char)}.
 * The method should write the low‑order byte of the supplied character
 * into the internal {@code ByteBuffer}.
 */
public class DirectJson_writeRaw_8_SBTest {

    @Test
    public void testWriteRaw() throws Exception {
        // Arrange: create a DirectJson instance and obtain its internal buffer via reflection.
        DirectJson directJson = new DirectJson();

        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);

        // Ensure the buffer is in a known state.
        buffer.clear();

        // Act: write a normal ASCII character.
        directJson.writeRaw('A');

        // Assert: the buffer should contain exactly one byte equal to (byte)'A'.
        assertEquals("Buffer position after first write", 1, buffer.position());
        buffer.flip();
        assertEquals("Byte written for 'A'", (byte) 'A', buffer.get());

        // Reset for a second check with a non‑ASCII character.
        buffer.clear();

        // Act: write a character whose low byte is not the same as the character value.
        char nonAscii = '\u0123'; // low byte = 0x23
        directJson.writeRaw(nonAscii);

        // Assert: only the low-order byte is stored.
        assertEquals("Buffer position after second write", 1, buffer.position());
        buffer.flip();
        assertEquals("Low‑order byte of '\\u0123' should be stored",
                (byte) 0x23, buffer.get());
    }
}
