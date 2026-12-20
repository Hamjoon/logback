package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;

/**
 * Tests for {@link DirectJson#writeNumber(long)}.
 */
public class DirectJson_writeNumber_14_SBTest {

    /**
     * Creates a {@link DirectJson} instance with a writable {@link ByteBuffer}.
     * Tries the (int) constructor first; if unavailable falls back to the no‑arg
     * constructor and injects a buffer via reflection.
     */
    private static DirectJson createDirectJson() throws Exception {
        try {
            Constructor<DirectJson> ctor = DirectJson.class.getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            return ctor.newInstance(64);
        } catch (NoSuchMethodException e) {
            DirectJson directJson = new DirectJson();
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            bufferField.set(directJson, ByteBuffer.allocate(64));
            return directJson;
        }
    }

    @Test
    public void testWriteNumber() throws Exception {
        // --------------------------------------------------------------------
        // Create a DirectJson instance with a writable ByteBuffer.
        // --------------------------------------------------------------------
        final DirectJson directJson = createDirectJson();

        // --------------------------------------------------------------------
        // Obtain the KV separator used by DirectJson (normally ':').
        // --------------------------------------------------------------------
        Field kvSepField = DirectJson.class.getDeclaredField("KV_SEP");
        kvSepField.setAccessible(true);
        byte kvSep = kvSepField.getByte(directJson);
        final char kvSepChar = (char) kvSep;

        // --------------------------------------------------------------------
        // Helper to read the current content of the internal buffer as a String.
        // --------------------------------------------------------------------
        Supplier<String> bufferContent = () -> {
            try {
                Field bufferField = DirectJson.class.getDeclaredField("buffer");
                bufferField.setAccessible(true);
                ByteBuffer buf = (ByteBuffer) bufferField.get(directJson);
                int limit = buf.position();               // bytes written so far
                byte[] bytes = new byte[limit];
                System.arraycopy(buf.array(), 0, bytes, 0, limit);
                return new String(bytes, StandardCharsets.US_ASCII);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        };

        // --------------------------------------------------------------------
        // 1) Write the number 0 and verify the output.
        // --------------------------------------------------------------------
        directJson.writeNumber(0L);
        assertEquals("0" + kvSepChar, bufferContent.get());

        // Reset the buffer for the next scenario.
        {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            ByteBuffer buf = (ByteBuffer) bufferField.get(directJson);
            buf.clear(); // position = 0, limit = capacity
        }

        // --------------------------------------------------------------------
        // 2) Write a larger positive number and verify the exact digits and KV separator.
        // --------------------------------------------------------------------
        long testValue = 123456789L;
        directJson.writeNumber(testValue);
        assertEquals(Long.toString(testValue) + kvSepChar, bufferContent.get());

        // --------------------------------------------------------------------
        // 3) Write the maximum long value to ensure the algorithm handles the full range.
        // --------------------------------------------------------------------
        {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            ByteBuffer buf = (ByteBuffer) bufferField.get(directJson);
            buf.clear();
        }
        long maxLong = Long.MAX_VALUE; // 9223372036854775807
        directJson.writeNumber(maxLong);
        assertEquals(Long.toString(maxLong) + kvSepChar, bufferContent.get());
    }
}
