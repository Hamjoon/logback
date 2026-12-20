package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_checkSpace_22_SBTest {

    @Test
    public void testCheckSpace() throws Exception {
        // Create instance
        DirectJson dj = new DirectJson();

        // Prepare a tiny direct buffer (capacity = 10)
        ByteBuffer tiny = ByteBuffer.allocateDirect(10);
        // Fill first two bytes with known values
        tiny.put((byte) 1);
        tiny.put((byte) 2);
        // Move position near the end (position = 8)
        tiny.position(8);

        // Inject the tiny buffer into the DirectJson instance via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj, tiny);

        // 1) Call with a size that does NOT require resizing (8 + 1 < 10)
        dj.checkSpace(1);
        ByteBuffer afterFirst = (ByteBuffer) bufferField.get(dj);
        assertEquals("Buffer should not have been resized", 10, afterFirst.capacity());

        // 2) Call with a size that DOES require resizing (8 + 5 >= 10)
        dj.checkSpace(5);
        ByteBuffer afterSecond = (ByteBuffer) bufferField.get(dj);
        // Expected new capacity = (oldCapacity + size) * 2 = (10 + 5) * 2 = 30
        assertEquals("Buffer should have been resized to 30 bytes", 30, afterSecond.capacity());

        // Verify that the original data survived the resize
        assertEquals("First byte should be preserved after resize", (byte) 1, afterSecond.get(0));
        assertEquals("Second byte should be preserved after resize", (byte) 2, afterSecond.get(1));
    }
}
