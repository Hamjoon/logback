package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_checkSpace_22_SBTest {

    @Test
    public void testCheckSpace() throws Exception {
        // Create instance of DirectJson
        DirectJson dj = new DirectJson();

        // Prepare a small direct ByteBuffer (capacity = 10)
        ByteBuffer original = ByteBuffer.allocateDirect(10);
        // Write two bytes so we can verify they survive the resize
        original.put((byte) 0x11);
        original.put((byte) 0x22);
        // Move position near the end to force a resize when we request more space
        original.position(8); // position = 8, capacity = 10

        // Inject the prepared buffer into the DirectJson instance via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(dj, original);

        // Call checkSpace with a size that will exceed the current capacity
        // 8 (current position) + 5 (size) = 13 >= 10 => resize should happen
        dj.checkSpace(5);

        // Retrieve the (potentially new) buffer after the call
        ByteBuffer after = (ByteBuffer) bufferField.get(dj);

        // Expected new capacity: (oldCapacity + size) * 2 = (10 + 5) * 2 = 30
        int expectedCapacity = (10 + 5) * 2;
        assertEquals("Buffer should have been resized to the expected capacity", expectedCapacity, after.capacity());

        // The position should be preserved (still 8) after the copy
        assertEquals("Buffer position should be preserved after resize", 8, after.position());

        // Verify that the first two bytes are still intact
        byte b0 = after.get(0);
        byte b1 = after.get(1);
        assertEquals("First byte should be preserved after resize", (byte) 0x11, b0);
        assertEquals("Second byte should be preserved after resize", (byte) 0x22, b1);
    }
}
