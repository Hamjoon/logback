package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Tests for {@link TeeOutputStream#write(int)}.
 *
 * The original test assumed a constructor {@code TeeOutputStream(OutputStream, PrintStream)},
 * but the actual {@code TeeOutputStream} in this project only provides a
 * {@code TeeOutputStream(PrintStream)} constructor.  The test has therefore been
 * rewritten to use the correct constructor and to avoid type‑mismatch problems
 * with Hamcrest matchers for primitive arrays.
 */
public class TeeOutputStream_write_1_SBTest {

    @Test
    public void testWriteWithMockTarget() throws IOException {
        // ----- Scenario 1: target PrintStream is a mock -----
        PrintStream mockTarget = Mockito.mock(PrintStream.class);
        TeeOutputStream tee = new TeeOutputStream(mockTarget);

        int byteToWrite = 'A'; // 0x41
        tee.write(byteToWrite);

        // Verify that the byte was written to the mock PrintStream
        Mockito.verify(mockTarget, Mockito.times(1)).write(byteToWrite);
    }

    @Test
    public void testWriteWithRealTargetAndCapture() throws IOException {
        // ----- Scenario 2: target PrintStream is a real instance backed by a ByteArrayOutputStream -----
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream realTarget = new PrintStream(baos);
        TeeOutputStream tee = new TeeOutputStream(realTarget);

        int byteToWrite = 0x7F;
        tee.write(byteToWrite);
        tee.flush(); // ensure data is pushed to the underlying stream

        // Verify that the byte was written to the underlying ByteArrayOutputStream
        byte[] content = baos.toByteArray();
        assertEquals("ByteArrayOutputStream should contain exactly one byte", 1, content.length);
        assertEquals("Byte written to the underlying stream should match the input",
                (byte) byteToWrite, content[0]);
    }

    @Test
    public void testWriteWithNullTarget() throws IOException {
        // ----- Scenario 3: target PrintStream is null -----
        TeeOutputStream tee = new TeeOutputStream(null);

        // No exception should be thrown when writing
        int byteToWrite = 0x55;
        tee.write(byteToWrite);
        // nothing else to verify – the implementation should simply ignore a null target
    }
}
