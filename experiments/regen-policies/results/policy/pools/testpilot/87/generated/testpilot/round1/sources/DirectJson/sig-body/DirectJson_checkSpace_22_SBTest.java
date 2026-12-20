package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#checkSpace(int)}.
 */
public class DirectJson_checkSpace_22_SBTest {

    @Test
    public void testCheckSpace() throws Exception {
        // Create instance
        DirectJson dj = new DirectJson();

        // Access the private 'buffer' field
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);

        // -------------------------------------------------
        // 1) No resize needed (position + size < capacity)
        // -------------------------------------------------
        ByteBuffer small = ByteBuffer.allocateDirect(10); // capacity 10
        // Fill with 2 bytes so position = 2
        small.put((byte) 0x11);
        small.put((byte) 0x22);
        // Inject the buffer
        bufferField.set(dj, small);

        // Capture reference before call
        ByteBuffer beforeNoResize = (ByteBuffer) bufferField.get(dj);
        // Call checkSpace with a size that fits
        dj.checkSpace(5); // 2 (position) + 5 = 7 < 10

        // Buffer should be unchanged
        ByteBuffer afterNoResize = (ByteBuffer) bufferField.get(dj);
        assertSame("Buffer should not be replaced when there is enough space",
                beforeNoResize, afterNoResize);
        // Position should remain unchanged
        assertEquals(2, afterNoResize.position());

        // -------------------------------------------------
        // 2) Resize needed (position + size >= capacity)
        // -------------------------------------------------
        // Reset buffer to a fresh small buffer
        ByteBuffer small2 = ByteBuffer.allocateDirect(10);
        small2.put((byte) 0xAA);
        small2.put((byte) 0xBB);
        small2.put((byte) 0xCC); // position = 3
        bufferField.set(dj, small2);

        // Capture reference before resize
        ByteBuffer beforeResize = (ByteBuffer) bufferField.get(dj);
        // Call checkSpace with a size that forces a resize
        dj.checkSpace(8); // 3 + 8 = 11 >= 10

        // Retrieve the new buffer
        ByteBuffer afterResize = (ByteBuffer) bufferField.get(dj);
        // Buffer should be a new instance
        assertNotSame("Buffer should be replaced when not enough space", beforeResize, afterResize);
        // Expected new capacity = (old capacity + size) * 2 = (10 + 8) * 2 = 36
        assertEquals("New buffer should have the expected capacity", 36, afterResize.capacity());
        // Position should be equal to the amount of data copied (old position)
        assertEquals("New buffer position should match old data length", 3, afterResize.position());

        // Verify that the original bytes are preserved
        afterResize.flip(); // set limit = position, position = 0 for reading
        assertEquals((byte) 0xAA, afterResize.get());
        assertEquals((byte) 0xBB, afterResize.get());
        assertEquals((byte) 0xCC, afterResize.get());
    }
}
