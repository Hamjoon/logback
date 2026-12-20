package ch.qos.logback.core.net;

import org.junit.Before;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.io.IOException;
import java.io.ObjectOutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * JUnit 4 test suite for {@link AutoFlushingObjectWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional verification of {@code write(Object)}</li>
 *   <li>Automatic reset behaviour according to {@code resetFrequency}</li>
 *   <li>Exception propagation from the underlying {@link ObjectOutputStream}</li>
 *   <li>Edge‑case handling (zero or negative reset frequency, null stream)</li>
 * </ul>
 */
public class AutoFlushingObjectWriterTest {

    // -------------------------------------------------------------------------
    // 1. Public methods (including constructor) extracted from the class
    // -------------------------------------------------------------------------
    // public AutoFlushingObjectWriter(ObjectOutputStream objectOutputStream, int resetFrequency)
    // public void write(Object object) throws IOException
    // (the private method preventMemoryLeak() is exercised indirectly)

    private ObjectOutputStream mockStream;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Before
    public void setUp() {
        // Create a fresh Mockito mock before each test
        mockStream = mock(ObjectOutputStream.class);
    }

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void write_ShouldCallWriteObjectAndFlush_WithoutResetWhenBelowFrequency()
            throws IOException {
        // Arrange
        int resetFrequency = 5; // larger than number of writes in this test
        AutoFlushingObjectWriter writer =
                new AutoFlushingObjectWriter(mockStream, resetFrequency);
        String payload = "test-payload";

        // Act
        writer.write(payload);

        // Assert
        verify(mockStream, times(1)).writeObject(payload);
        verify(mockStream, times(1)).flush();
        // reset should NOT be called because writeCounter (1) < resetFrequency (5)
        verify(mockStream, never()).reset();
    }

    // -------------------------------------------------------------------------
    // 3. Reset‑frequency edge cases
    // -------------------------------------------------------------------------

    @Test
    public void write_ShouldResetStream_WhenWriteCounterReachesResetFrequency()
            throws IOException {
        // Arrange
        int resetFrequency = 3;
        AutoFlushingObjectWriter writer =
                new AutoFlushingObjectWriter(mockStream, resetFrequency);

        // Act – call write three times
        writer.write("first");
        writer.write("second");
        writer.write("third"); // this call should trigger a reset

        // Assert
        verify(mockStream, times(3)).writeObject(any());
        verify(mockStream, times(3)).flush();
        // reset should be called exactly once, after the third write
        verify(mockStream, times(1)).reset();
    }

    @Test
    public void write_ShouldResetMultipleTimes_AccordingToFrequency()
            throws IOException {
        // Arrange
        int resetFrequency = 2;
        AutoFlushingObjectWriter writer =
                new AutoFlushingObjectWriter(mockStream, resetFrequency);

        // Act – five writes → resets after 2nd and 4th writes
        writer.write("a");
        writer.write("b"); // reset #1
        writer.write("c");
        writer.write("d"); // reset #2
        writer.write("e"); // no reset yet

        // Assert
        verify(mockStream, times(5)).writeObject(any());
        verify(mockStream, times(5)).flush();
        verify(mockStream, times(2)).reset();
    }

    @Test
    public void write_WithZeroResetFrequency_ShouldResetOnEveryWrite()
            throws IOException {
        // Arrange
        int resetFrequency = 0; // edge case: threshold is zero
        AutoFlushingObjectWriter writer =
                new AutoFlushingObjectWriter(mockStream, resetFrequency);

        // Act – three writes
        writer.write("x");
        writer.write("y");
        writer.write("z");

        // Assert
        verify(mockStream, times(3)).writeObject(any());
        verify(mockStream, times(3)).flush();
        // Because ++writeCounter (1) >= 0 is always true, reset is called each time
        verify(mockStream, times(3)).reset();
    }

    @Test
    public void write_WithNegativeResetFrequency_ShouldResetOnEveryWrite()
            throws IOException {
        // Arrange
        int resetFrequency = -1; // another edge case
        AutoFlushingObjectWriter writer =
                new AutoFlushingObjectWriter(mockStream, resetFrequency);

        // Act – two writes
        writer.write("one");
        writer.write("two");

        // Assert
        verify(mockStream, times(2)).writeObject(any());
        verify(mockStream, times(2)).flush();
        // Since writeCounter (1) >= -1 is true, reset occurs each call
        verify(mockStream, times(2)).reset();
    }

    // -------------------------------------------------------------------------
    // 4. Exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void write_ShouldPropagateIOException_FromWriteObject()
            throws IOException {
        // Arrange
        IOException ioException = new IOException("simulated writeObject failure");
        doThrow(ioException).when(mockStream).writeObject(any());

        AutoFlushingObjectWriter writer =
                new AutoFlushingObjectWriter(mockStream, 10);

        // Expect the same exception to be thrown
        thrown.expect(IOException.class);
        thrown.expectMessage("simulated writeObject failure");

        // Act
        writer.write(new Object()); // should throw
    }

    @Test
    public void write_ShouldPropagateIOException_FromFlush()
            throws IOException {
        // Arrange
        doThrow(new IOException("simulated flush failure"))
                .when(mockStream).flush();

        AutoFlushingObjectWriter writer =
                new AutoFlushingObjectWriter(mockStream, 10);

        thrown.expect(IOException.class);
        thrown.expectMessage("simulated flush failure");

        // Act
        writer.write("any");
    }

    @Test
    public void write_ShouldPropagateIOException_FromReset()
            throws IOException {
        // Arrange
        // resetFrequency = 1 forces a reset after the first write
        AutoFlushingObjectWriter writer =
                new AutoFlushingObjectWriter(mockStream, 1);
        doThrow(new IOException("simulated reset failure"))
                .when(mockStream).reset();

        thrown.expect(IOException.class);
        thrown.expectMessage("simulated reset failure");

        // Act
        writer.write("trigger-reset");
    }

    // -------------------------------------------------------------------------
    // 5. Null stream handling (not explicitly guarded by the class)
    // -------------------------------------------------------------------------

    @Test
    public void write_WithNullUnderlyingStream_ShouldThrowNullPointerException()
            throws IOException {
        // Arrange
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(null, 5);

        thrown.expect(NullPointerException.class);

        // Act
        writer.write("does-not-matter");
    }
}
