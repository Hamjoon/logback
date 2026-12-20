package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Tests for {@link TeeOutputStream#write(int)}.
 */
public class TeeOutputStream_write_1_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: two independent output streams to capture the written byte
        ByteArrayOutputStream out1 = new ByteArrayOutputStream();
        ByteArrayOutputStream out2 = new ByteArrayOutputStream();

        // TeeOutputStream expects PrintStream instances, so wrap the ByteArrayOutputStreams
        PrintStream ps1 = new PrintStream(out1, true);
        PrintStream ps2 = new PrintStream(out2, true);

        TeeOutputStream tee = new TeeOutputStream(ps1, ps2);
        int byteToWrite = 0x41; // ASCII 'A'

        // Act: write a single byte through the tee stream
        tee.write(byteToWrite);
        // Ensure any buffered data is flushed
        tee.flush();

        // Assert: both underlying streams received exactly the same byte
        assertEquals("First stream should contain one byte", 1, out1.size());
        assertEquals("Second stream should contain one byte", 1, out2.size());

        assertEquals("First stream byte mismatch",
                (byte) byteToWrite, out1.toByteArray()[0]);
        assertEquals("Second stream byte mismatch",
                (byte) byteToWrite, out2.toByteArray()[0]);
    }
}
