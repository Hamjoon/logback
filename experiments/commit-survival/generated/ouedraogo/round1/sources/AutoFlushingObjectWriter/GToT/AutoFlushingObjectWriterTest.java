package ch.qos.logback.core.net;

import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.io.ObjectOutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AutoFlushingObjectWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal operation – write, flush and conditional reset</li>
 *   <li>edge cases for {@code resetFrequency} (zero, negative, large values)</li>
 *   <li>exception propagation from the underlying {@link ObjectOutputStream}</li>
 * </ul>
 *
 * The tests use real instances of {@link AutoFlushingObjectWriter}
 * but a mocked {@link ObjectOutputStream} (allowed because it is a JDK class,
 * not part of the Logback library) to verify interactions.
 */
@RunWith(MockitoJUnitRunner.class)
public class AutoFlushingObjectWriterTest {

    @Mock
    private ObjectOutputStream mockStream;

    private static final Object DUMMY_OBJECT = new Object();

    /**
     * Helper that creates a writer backed by the {@link #mockStream}.
     *
     * @param resetFrequency frequency used for resetting the stream
     * @return a new {@link AutoFlushingObjectWriter}
     */
    private AutoFlushingObjectWriter newWriter(int resetFrequency) {
        return new AutoFlushingObjectWriter(mockStream, resetFrequency);
    }

    /* -------------------------------------------------------------
     *  Tests for normal behaviour and reset‑frequency handling
     * ------------------------------------------------------------- */

    @Test
    public void write_InvokesWriteObjectAndFlush_WithoutReset_WhenBelowThreshold() throws IOException {
        AutoFlushingObjectWriter writer = newWriter(3); // threshold > number of writes

        writer.write(DUMMY_OBJECT);
        writer.write(DUMMY_OBJECT);

        // verify order: writeObject -> flush for each call
        InOrder inOrder = inOrder(mockStream);
        inOrder.verify(mockStream, times(2)).writeObject(DUMMY_OBJECT);
        inOrder.verify(mockStream, times(2)).flush();

        // reset should never be called because threshold (3) is not reached
        verify(mockStream, never()).reset();
    }

    @Test
    public void write_ResetsWhenThresholdIsReached() throws IOException {
        AutoFlushingObjectWriter writer = newWriter(2); // reset after every 2 writes

        writer.write(DUMMY_OBJECT); // 1st write – no reset yet
        writer.write(DUMMY_OBJECT); // 2nd write – should trigger reset

        // writeObject and flush called twice each
        verify(mockStream, times(2)).writeObject(DUMMY_OBJECT);
        verify(mockStream, times(2)).flush();

        // reset called exactly once after the second write
        verify(mockStream, times(1)).reset();
    }

    @Test
    public void write_ResetsEveryWrite_WhenResetFrequencyIsZero() throws IOException {
        AutoFlushingObjectWriter writer = newWriter(0); // special case: always reset

        writer.write(DUMMY_OBJECT);
        writer.write(DUMMY_OBJECT);
        writer.write(DUMMY_OBJECT);

        verify(mockStream, times(3)).writeObject(DUMMY_OBJECT);
        verify(mockStream, times(3)).flush();
        // reset called on each write
        verify(mockStream, times(3)).reset();
    }

    @Test
    public void write_ResetsEveryWrite_WhenResetFrequencyIsNegative() throws IOException {
        AutoFlushingObjectWriter writer = newWriter(-5); // negative treated like “always reset”

        writer.write(DUMMY_OBJECT);
        writer.write(DUMMY_OBJECT);

        verify(mockStream, times(2)).writeObject(DUMMY_OBJECT);
        verify(mockStream, times(2)).flush();
        verify(mockStream, times(2)).reset();
    }

    @Test
    public void write_NeverResets_WithVeryLargeResetFrequency() throws IOException {
        AutoFlushingObjectWriter writer = newWriter(Integer.MAX_VALUE); // practically never reached

        for (int i = 0; i < 5; i++) {
            writer.write(DUMMY_OBJECT);
        }

        verify(mockStream, times(5)).writeObject(DUMMY_OBJECT);
        verify(mockStream, times(5)).flush();
        verify(mockStream, never()).reset();
    }

    /* -------------------------------------------------------------
     *  Tests for exception handling – the writer must propagate
     *  any IOException coming from the underlying stream.
     * ------------------------------------------------------------- */

    @Test(expected = IOException.class)
    public void write_PropagatesIOException_FromWriteObject() throws IOException {
        // arrange: make writeObject throw
        doThrow(new IOException("writeObject failure")).when(mockStream).writeObject(any());

        AutoFlushingObjectWriter writer = newWriter(1);
        writer.write(DUMMY_OBJECT); // should throw
    }

    @Test(expected = IOException.class)
    public void write_PropagatesIOException_FromFlush() throws IOException {
        // arrange: make flush throw
        doThrow(new IOException("flush failure")).when(mockStream).flush();

        AutoFlushingObjectWriter writer = newWriter(1);
        writer.write(DUMMY_OBJECT); // should throw
    }

    @Test(expected = IOException.class)
    public void write_PropagatesIOException_FromReset() throws IOException {
        // arrange: reset will be triggered after the first write
        doNothing().when(mockStream).writeObject(any());
        doNothing().when(mockStream).flush();
        doThrow(new IOException("reset failure")).when(mockStream).reset();

        AutoFlushingObjectWriter writer = newWriter(1);
        writer.write(DUMMY_OBJECT); // reset is called and throws
    }

    /* -------------------------------------------------------------
     *  Constructor sanity checks (no public getters, but we can still
     *  verify that the object can be instantiated with any int value)
     * ------------------------------------------------------------- */

    @Test
    public void constructor_AllowsZeroAndNegativeResetFrequency() {
        // Zero
        new AutoFlushingObjectWriter(mockStream, 0);
        // Negative
        new AutoFlushingObjectWriter(mockStream, -10);
        // No exception expected – the behaviour is exercised in the
        // write‑method tests above.
    }
}
