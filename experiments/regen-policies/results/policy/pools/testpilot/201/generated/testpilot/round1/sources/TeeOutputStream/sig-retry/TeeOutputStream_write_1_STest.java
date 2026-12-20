package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Tests the {@link TeeOutputStream#write(int)} method.
 */
public class TeeOutputStream_write_1_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: two independent output streams that will capture the written bytes
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();

        // TeeOutputStream expects PrintStream instances, so wrap the ByteArrayOutputStreams
        PrintStream ps1 = new PrintStream(out1);
        PrintStream ps2 = new PrintStream(out2);

        // The TeeOutputStream should forward every write to both underlying streams
        TeeOutputStream tee = new TeeOutputStream(ps1, ps2);

        // Act: write a single byte
        int b = 'Z'; // 0x5A
        tee.write(b);
        // Ensure any buffered data is flushed to the underlying ByteArrayOutputStreams
        tee.flush();

        // Assert: both underlying streams received exactly the same byte
        byte[] expected = new byte[] { (byte) b };
        assertArrayEquals("First underlying stream did not receive the expected byte",
                expected, out1.toByteArray());
        assertArrayEquals("Second underlying stream did not receive the expected byte",
                expected, out2.toByteArray());
    }
}
