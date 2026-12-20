package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@code writeSep()} method of {@link DirectJson}.
 * The method should write the key‑value separator (a colon ':')
 * into the underlying {@link ByteBuffer}.
 */
public class DirectJson_writeSep_12_SBTest {

    @Test
    public void testWriteSep() throws Exception {
        // Prepare a writable ByteBuffer with enough capacity.
        ByteBuffer buffer = ByteBuffer.allocate(10);

        // DirectJson does not expose a public constructor that accepts a buffer.
        // Use the no‑arg (package‑private) constructor and inject the buffer via reflection.
        Constructor<DirectJson> ctor = DirectJson.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        DirectJson directJson = ctor.newInstance();

        // Inject our buffer into the private 'buffer' field.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, buffer);

        // Invoke the method under test.
        directJson.writeSep();

        // Retrieve the (now‑populated) internal buffer to verify the result.
        ByteBuffer internalBuffer = (ByteBuffer) bufferField.get(directJson);

        // The buffer position should have advanced by the length of KV_SEP (1 byte).
        assertEquals("Buffer position should be 1 after writeSep()", 1, internalBuffer.position());

        // Verify that the written byte is the colon character ':' (ASCII 58).
        internalBuffer.flip(); // prepare for reading from the beginning
        byte writtenByte = internalBuffer.get();
        assertEquals("writeSep() must write ':' as the separator", (byte) ':', writtenByte);
    }
}
