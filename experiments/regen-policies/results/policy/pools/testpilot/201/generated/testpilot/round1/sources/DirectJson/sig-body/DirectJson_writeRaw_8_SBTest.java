package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link DirectJson#writeRaw(char)}.
 */
public class DirectJson_writeRaw_8_SBTest {

    @Test
    public void testWriteRaw() {
        // Prepare a buffer with enough capacity.
        ByteBuffer buffer = ByteBuffer.allocate(10);
        DirectJson directJson = null;

        // Try to instantiate DirectJson via a (ByteBuffer) constructor if it exists.
        try {
            Constructor<DirectJson> ctor = DirectJson.class.getConstructor(ByteBuffer.class);
            directJson = ctor.newInstance(buffer);
        } catch (NoSuchMethodException ignored) {
            // No such constructor – fall back to the default constructor and inject the buffer via reflection.
            try {
                directJson = DirectJson.class.getDeclaredConstructor().newInstance();
                Field bufferField = DirectJson.class.getDeclaredField("buffer");
                bufferField.setAccessible(true);
                bufferField.set(directJson, buffer);
            } catch (Exception e) {
                fail("Failed to create DirectJson instance via reflection: " + e);
                return;
            }
        } catch (Exception e) {
            fail("Failed to instantiate DirectJson: " + e);
            return;
        }

        // The character we will write.
        char testChar = 'Z';

        // Invoke the method under test.
        directJson.writeRaw(testChar);

        // Verify that exactly one byte was written and that it matches the character's low‑order byte.
        assertEquals("Buffer position should be 1 after writing one char", 1, buffer.position());
        assertEquals("Byte stored in buffer should equal the raw char value",
                (byte) testChar, buffer.get(0));
    }
}
