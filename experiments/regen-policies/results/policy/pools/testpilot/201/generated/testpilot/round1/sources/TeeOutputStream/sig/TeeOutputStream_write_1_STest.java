package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Tests the {@link TeeOutputStream#write(int)} method.
 */
public class TeeOutputStream_write_1_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: two independent output streams that will capture the written bytes
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();

        // The TeeOutputStream should forward every write to both underlying streams
        TeeOutputStream tee = new TeeOutputStream(out1, out2);

        // Act: write a single byte
        int b = 'Z'; // 0x5A
        tee.write(b);

        // Assert: both underlying streams received exactly the same byte
        byte[] expected = new byte[] { (byte) b };
        assertArrayEquals("First underlying stream did not receive the expected byte", expected, out1.toByteArray());
        assertArrayEquals("Second underlying stream did not receive the expected byte", expected, out2.toByteArray());
    }
}
