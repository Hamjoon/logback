package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Field;

public class DirectJson_checkSpace_22_SBTest {

    @Test
    public void testCheckSpace() throws Exception {
        // Create an instance of DirectJson
        DirectJson directJson = new DirectJson();

        // --------------------------------------------------------------------
        // 1) Verify that the buffer is expanded when the required size exceeds
        //    the current capacity.
        // --------------------------------------------------------------------
        // Prepare a tiny direct buffer (capacity = 10) and fill first 8 bytes.
        ByteBuffer tinyBuffer = ByteBuffer.allocateDirect(10);
        for (int i = 0; i < 8; i++) {
            tinyBuffer.put((byte) i); // position becomes 8
        }

        // Inject the tiny buffer into the DirectJson instance via reflection.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, tinyBuffer);

        // Call checkSpace with a size that forces an expansion (8 + 5 >= 10).
        directJson.checkSpace(5);

        // Retrieve the (potentially) new buffer.
        ByteBuffer expandedBuffer = (ByteBuffer) bufferField.get(directJson);

        // Expected new capacity: (oldCapacity + size) * 2 = (10 + 5) * 2 = 30
        assertEquals("Buffer should have been expanded to capacity 30", 30, expandedBuffer.capacity());

        // Verify that the original 8 bytes are still present after the expansion.
        expandedBuffer.flip(); // prepare for reading from position 0
        for (int i = 0; i < 8; i++) {
            assertEquals("Byte at index " + i + " should be preserved after expansion",
                    (byte) i, expandedBuffer.get());
        }

        // --------------------------------------------------------------------
        // 2) Verify that the buffer is NOT expanded when there is enough space.
        // --------------------------------------------------------------------
        // Prepare a fresh buffer with ample capacity.
        ByteBuffer ampleBuffer = ByteBuffer.allocateDirect(20);
        ampleBuffer.position(2); // simulate having written 2 bytes already

        // Inject this buffer and keep a reference to it.
        bufferField.set(directJson, ampleBuffer);
        ByteBuffer beforeCall = ampleBuffer;

        // Call checkSpace with a size that fits (2 + 3 < 20).
        directJson.checkSpace(3);

        // Retrieve the buffer again and ensure it is the same instance.
        ByteBuffer afterCall = (ByteBuffer) bufferField.get(directJson);
        assertSame("Buffer should remain the same when there is sufficient space", beforeCall, afterCall);
    }
}
