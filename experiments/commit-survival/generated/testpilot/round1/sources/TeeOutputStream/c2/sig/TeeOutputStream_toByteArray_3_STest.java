package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toByteArray()}.
 */
public class TeeOutputStream_toByteArray_3_STest {

    @Test
    public void testToByteArray() throws IOException {
        // a sink that discards everything – we only care about the captured bytes
        OutputStream devNull = new OutputStream() {
            @Override
            public void write(int b) {
                // discard
            }
        };

        // the stream that will hold the data we can later retrieve via toByteArray()
        ByteArrayOutputStream capture = new ByteArrayOutputStream();

        // TeeOutputStream writes to both devNull and capture
        TeeOutputStream tee = new TeeOutputStream(devNull, capture);

        // first write
        byte[] first = "Hello".getBytes(StandardCharsets.UTF_8);
        tee.write(first);
        // second write (single‑byte write to also exercise that overload)
        tee.write(' ');
        // third write
        byte[] third = "World!".getBytes(StandardCharsets.UTF_8);
        tee.write(third);
        tee.flush();

        // Expected concatenation of all writes
        byte[] expected = "Hello World!".getBytes(StandardCharsets.UTF_8);

        // Verify that toByteArray returns exactly what has been written
        assertArrayEquals("Captured bytes should match the data written through TeeOutputStream",
                expected, tee.toByteArray());

        // Ensure that subsequent calls return the same data (no mutation)
        assertArrayEquals("Subsequent calls to toByteArray must be idempotent",
                expected, tee.toByteArray());

        // Closing should not affect the captured byte array
        tee.close();
        assertArrayEquals("Byte array after close should remain unchanged",
                expected, tee.toByteArray());
    }
}
