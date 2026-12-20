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
 * The original test used a constructor that does not exist in the current
 * {@code TeeOutputStream} implementation.  The class now only provides a
 * single‑argument constructor that accepts a {@link PrintStream}.  This
 * test has been rewritten to use that constructor while preserving the
 * original intent:
 *
 * <ul>
 *   <li>Verify that a real {@link PrintStream} wrapped around a
 *       {@link ByteArrayOutputStream} receives the written byte.</li>
 *   <li>Verify that a mocked {@link PrintStream} receives the same byte.</li>
 *   <li>Ensure that passing {@code null} as the target does not throw a
 *       {@link NullPointerException} and that the write operation still
 *       completes without error.</li>
 * </ul>
 */
public class TeeOutputStream_write_1_SBTest {

    @Test
    public void testWriteToRealPrintStream() throws IOException {
        // Arrange: a real ByteArrayOutputStream wrapped in a PrintStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream realPrintStream = new PrintStream(baos, true, "UTF-8");

        // Create the TeeOutputStream with the real PrintStream
        TeeOutputStream tee = new TeeOutputStream(realPrintStream);

        // Act: write a single byte (the ASCII code for 'A')
        int byteToWrite = 'A';
        tee.write(byteToWrite);
        tee.flush(); // ensure data is pushed to the underlying stream

        // Assert: the byte must be present in the ByteArrayOutputStream
        byte[] result = baos.toByteArray();
        assertEquals("ByteArrayOutputStream should contain exactly one byte", 1, result.length);
        assertEquals("The written byte should match the input", (byte) byteToWrite, result[0]);
    }

    @Test
    public void testWriteToMockPrintStream() throws IOException {
        // Arrange: a mock PrintStream
        PrintStream mockPrintStream = Mockito.mock(PrintStream.class);

        // Create the TeeOutputStream with the mock PrintStream
        TeeOutputStream tee = new TeeOutputStream(mockPrintStream);

        // Act: write a single byte
        int byteToWrite = 'A';
        tee.write(byteToWrite);
        tee.flush();

        // Verify that the mock PrintStream received the same byte exactly once
        Mockito.verify(mockPrintStream, Mockito.times(1)).write(byteToWrite);
    }

    @Test
    public void testWriteWithNullTarget() throws IOException {
        // Arrange: a TeeOutputStream with a null target (should be a no‑op)
        TeeOutputStream tee = new TeeOutputStream(null);

        // Act & Assert: writing must not throw an NPE
        int byteToWrite = 'A';
        tee.write(byteToWrite);
        tee.flush(); // also should be safe
    }
}
