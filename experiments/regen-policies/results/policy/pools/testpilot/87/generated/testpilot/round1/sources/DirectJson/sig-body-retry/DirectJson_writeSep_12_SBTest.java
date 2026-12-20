package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;

/**
 * Tests the {@code writeSep()} method of {@link DirectJson}.
 * The method should write the key‑value separator (a colon) into the underlying buffer.
 *
 * This test uses reflection to inject a {@link ByteBuffer} into a {@link DirectJson}
 * instance because the public API only provides a no‑argument constructor.
 */
public class DirectJson_writeSep_12_SBTest {

    @Test
    public void testWriteSep() throws Exception {
        // Prepare a buffer with enough capacity.
        ByteBuffer buffer = ByteBuffer.allocate(10);

        // DirectJson has only a no‑arg constructor.
        DirectJson directJson = new DirectJson();

        // Inject the buffer into the DirectJson instance via reflection.
        // The actual field name in Logback's DirectJson is "buf".
        // If the implementation changes, we fall back to "buffer".
        Field bufField;
        try {
            bufField = DirectJson.class.getDeclaredField("buf");
        } catch (NoSuchFieldException e) {
            // fallback for possible alternative field name
            bufField = DirectJson.class.getDeclaredField("buffer");
        }
        bufField.setAccessible(true);
        bufField.set(directJson, buffer);

        // Invoke the method under test.
        directJson.writeSep();

        // Flip the buffer to prepare for reading.
        buffer.flip();

        // Extract the written bytes.
        byte[] written = new byte[buffer.remaining()];
        buffer.get(written);
        String result = new String(written, StandardCharsets.UTF_8);

        // The separator defined in DirectJson is a single colon.
        assertEquals(":", result);
    }
}
