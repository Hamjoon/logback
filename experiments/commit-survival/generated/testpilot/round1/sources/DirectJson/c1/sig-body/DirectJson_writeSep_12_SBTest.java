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

        // DirectJson does not have a public no‑arg constructor that accepts a buffer,
        // so we obtain the (package‑private) constructor via reflection.
        Constructor<DirectJson> ctor = DirectJson.class.getDeclaredConstructor(ByteBuffer.class);
        ctor.setAccessible(true);
        DirectJson directJson = ctor.newInstance(buffer);

        // Invoke the method under test.
        directJson.writeSep();

        // Access the private 'buffer' field to inspect its contents.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer internalBuffer = (ByteBuffer) bufferField.get(directJson);

        // The buffer position should have advanced by the length of KV_SEP (1 byte).
        assertEquals("Buffer position should be 1 after writeSep()", 1, internalBuffer.position());

        // Verify that the written byte is the colon character ':' (ASCII 58).
        internalBuffer.flip(); // prepare for reading from the beginning
        byte writtenByte = internalBuffer.get();
        assertEquals("writeSep() must write ':' as the separator", (byte) ':', writtenByte);
    }
}
