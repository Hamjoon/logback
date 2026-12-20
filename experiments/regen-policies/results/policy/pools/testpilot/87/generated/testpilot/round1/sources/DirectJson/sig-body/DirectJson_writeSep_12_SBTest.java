package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code writeSep()} method of {@link DirectJson}.
 * The method should write the key‑value separator (a colon) into the underlying buffer.
 */
public class DirectJson_writeSep_12_SBTest {

    @Test
    public void testWriteSep() {
        // Prepare a buffer with enough capacity.
        ByteBuffer buffer = ByteBuffer.allocate(10);

        // DirectJson writes directly into the supplied buffer.
        DirectJson directJson = new DirectJson(buffer);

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
