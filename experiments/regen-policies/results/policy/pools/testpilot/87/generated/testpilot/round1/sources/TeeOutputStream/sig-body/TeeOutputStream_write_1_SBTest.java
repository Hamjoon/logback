package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Tests for {@link TeeOutputStream#write(int)}.
 */
public class TeeOutputStream_write_1_SBTest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: a real ByteArrayOutputStream to capture the first target
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // A mock PrintStream to capture the second target
        PrintStream mockPrintStream = Mockito.mock(PrintStream.class);

        // Create the TeeOutputStream with both targets
        TeeOutputStream tee = new TeeOutputStream(baos, mockPrintStream);

        // Act: write a single byte (the ASCII code for 'A')
        int byteToWrite = 'A';
        tee.write(byteToWrite);

        // Assert: the byte must be present in the ByteArrayOutputStream
        byte[] result = baos.toByteArray();
        assertEquals("ByteArrayOutputStream should contain exactly one byte", 1, result.length);
        assertEquals("The written byte should match the input", (byte) byteToWrite, result[0]);

        // Verify that the mock PrintStream received the same byte
        Mockito.verify(mockPrintStream, Mockito.times(1)).write(byteToWrite);

        // -----------------------------------------------------------------
        // Additional check: when the secondary target is null, no NPE occurs
        // and the data is still written to the primary target.
        // -----------------------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        TeeOutputStream teeNoTarget = new TeeOutputStream(baos2, null);
        teeNoTarget.write(byteToWrite);

        byte[] result2 = baos2.toByteArray();
        assertEquals("ByteArrayOutputStream (null target) should contain exactly one byte", 1, result2.length);
        assertEquals("The written byte should match the input even when targetPS is null",
                (byte) byteToWrite, result2[0]);
    }
}
