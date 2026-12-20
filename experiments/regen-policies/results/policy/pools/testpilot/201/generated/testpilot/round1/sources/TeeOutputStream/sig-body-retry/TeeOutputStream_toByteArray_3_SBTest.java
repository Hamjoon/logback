package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link TeeOutputStream#toByteArray()}.
 */
public class TeeOutputStream_toByteArray_3_SBTest {

    @Test
    public void testToByteArray() throws IOException {
        // Arrange: a mock underlying PrintStream and the TeeOutputStream under test
        PrintStream mockUnderlying = Mockito.mock(PrintStream.class);
        TeeOutputStream tee = new TeeOutputStream(mockUnderlying);

        // Act: write two separate chunks of data
        byte[] firstChunk = "Hello".getBytes(StandardCharsets.UTF_8);
        byte[] secondChunk = ", World!".getBytes(StandardCharsets.UTF_8);

        tee.write(firstChunk);
        tee.write(secondChunk);
        tee.flush();

        // Assert: the captured byte array equals the concatenation of the two chunks
        byte[] expected = new byte[firstChunk.length + secondChunk.length];
        System.arraycopy(firstChunk, 0, expected, 0, firstChunk.length);
        System.arraycopy(secondChunk, 0, expected, firstChunk.length, secondChunk.length);

        assertArrayEquals("Captured bytes should match what was written", expected, tee.toByteArray());

        // Verify that the underlying PrintStream received the same data
        Mockito.verify(mockUnderlying).write(firstChunk);
        Mockito.verify(mockUnderlying).write(secondChunk);
        Mockito.verify(mockUnderlying).flush();
    }
}
