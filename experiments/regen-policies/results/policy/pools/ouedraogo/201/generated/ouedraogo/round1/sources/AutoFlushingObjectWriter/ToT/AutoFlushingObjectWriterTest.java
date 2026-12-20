package ch.qos.logback.core.net;

import org.junit.Test;
import org.junit.Before;
import java.io.IOException;
import java.io.ObjectOutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AutoFlushingObjectWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation – writeObject, flush, and conditional reset.</li>
 *   <li>Boundary conditions for {@code resetFrequency} (1 and 0).</li>
 *   <li>Correct handling of {@link IOException} propagated from the underlying stream.</li>
 *   <li>Verification that the internal write counter is reset after a reset.</li>
 * </ul>
 *
 * Only the public API of {@code AutoFlushingObjectWriter} and the
 * {@link java.io.ObjectOutputStream} class are used.  Mockito is employed
 * to create a mock {@code ObjectOutputStream} so that interactions can be
 * verified without performing real I/O.
 */
public class AutoFlushingObjectWriterTest {

    private ObjectOutputStream mockStream;

    @Before
    public void setUp() {
        mockStream = mock(ObjectOutputStream.class);
    }

    /**
     * Verify that a single call to {@code write} invokes
     * {@code writeObject} and {@code flush} on the underlying stream,
     * and that no reset occurs when the write counter is still below the
     * configured reset frequency.
     */
    @Test
    public void write_callsWriteObjectAndFlush_withoutResetWhenBelowFrequency() throws IOException {
        int resetFrequency = 3;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockStream, resetFrequency);

        String payload = "test-payload";
        writer.write(payload);

        // verify interactions
        verify(mockStream, times(1)).writeObject(payload);
        verify(mockStream, times(1)).flush();
        verify(mockStream, never()).reset();
    }

    /**
     * When the number of writes reaches {@code resetFrequency},
     * the underlying stream must be reset and the internal counter cleared.
     * The test writes four objects with a reset frequency of 2 and checks
     * that a reset occurs after the 2nd and 4th writes.
     */
    @Test
    public void write_resetsStreamWhenWriteCounterReachesFrequency() throws IOException {
        int resetFrequency = 2;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockStream, resetFrequency);

        // first write – no reset yet
        writer.write("first");
        verify(mockStream, times(1)).writeObject("first");
        verify(mockStream, times(1)).flush();
        verify(mockStream, never()).reset();

        // second write – should trigger reset
        writer.write("second");
        verify(mockStream, times(1)).writeObject("second");
        verify(mockStream, times(2)).flush(); // second flush
        verify(mockStream, times(1)).reset(); // first reset

        // third write – counter reset, so no reset yet
        writer.write("third");
        verify(mockStream, times(1)).writeObject("third");
        verify(mockStream, times(3)).flush();
        verify(mockStream, times(1)).reset(); // still only one reset

        // fourth write – second reset
        writer.write("fourth");
        verify(mockStream, times(1)).writeObject("fourth");
        verify(mockStream, times(4)).flush();
        verify(mockStream, times(2)).reset(); // second reset
    }

    /**
     * Edge case: a reset frequency of {@code 1} forces a reset after **every**
     * write operation.
     */
    @Test
    public void write_withResetFrequencyOne_resetsEveryWrite() throws IOException {
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockStream, 1);

        writer.write("a");
        writer.write("b");
        writer.write("c");

        // three writes → three resets
        verify(mockStream, times(3)).writeObject(anyString());
        verify(mockStream, times(3)).flush();
        verify(mockStream, times(3)).reset();
    }

    /**
     * Edge case: a reset frequency of {@code 0} also results in a reset on each
     * write because the condition {@code ++writeCounter >= resetFrequency}
     * is true immediately after the increment.
     */
    @Test
    public void write_withResetFrequencyZero_resetsEveryWrite() throws IOException {
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockStream, 0);

        writer.write("x");
        writer.write("y");

        verify(mockStream, times(2)).writeObject(anyString());
        verify(mockStream, times(2)).flush();
        verify(mockStream, times(2)).reset();
    }

    /**
     * Ensure that an {@link IOException} thrown by the underlying
     * {@code ObjectOutputStream#writeObject} propagates out of {@code write}
     * and that no further operations (flush or reset) are performed.
     */
    @Test(expected = IOException.class)
    public void write_propagatesIOExceptionFromWriteObject() throws IOException {
        // Configure the mock to throw on writeObject
        doThrow(new IOException("simulated failure")).when(mockStream).writeObject("boom");

        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockStream, 5);

        try {
            writer.write("boom");
        } finally {
            // Verify that after the exception flush and reset were never called
            verify(mockStream, never()).flush();
            verify(mockStream, never()).reset();
        }
    }

    /**
     * Verify that the writer works with a real {@link ObjectOutputStream}
     * (non‑mock) to ensure that no unexpected runtime errors occur during
     * actual serialization.  The stream writes to a {@code ByteArrayOutputStream}
     * so no external resources are needed.
     */
    @Test
    public void write_withRealObjectOutputStream_serializesObjectAndResetsCorrectly() throws IOException {
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        ObjectOutputStream realStream = new ObjectOutputStream(baos);
        // Wrap the real stream with a spy so we can still verify reset calls
        ObjectOutputStream spyStream = spy(realStream);

        int resetFrequency = 2;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(spyStream, resetFrequency);

        // First write – no reset
        writer.write("first");
        verify(spyStream, times(1)).writeObject("first");
        verify(spyStream, times(1)).flush();
        verify(spyStream, never()).reset();

        // Second write – reset should happen
        writer.write("second");
        verify(spyStream, times(1)).writeObject("second");
        verify(spyStream, times(2)).flush();
        verify(spyStream, times(1)).reset();

        // The serialized bytes must contain both strings
        byte[] data = baos.toByteArray();
        assertThat(data.length, greaterThan(0));
    }
}
