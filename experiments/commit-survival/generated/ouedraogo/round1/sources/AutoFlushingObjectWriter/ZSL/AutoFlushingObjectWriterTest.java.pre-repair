package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

/**
 * Unit tests for {@link AutoFlushingObjectWriter}.
 *
 * These tests verify that:
 * <ul>
 *   <li>{@code write(Object)} forwards the call to {@link ObjectOutputStream#writeObject(Object)}</li>
 *   <li>{@code write(Object)} always flushes the stream</li>
 *   <li>The automatic reset logic is triggered according to the supplied {@code resetFrequency}</li>
 *   <li>IOExceptions from the underlying {@link ObjectOutputStream} are propagated</li>
 * </ul>
 */
public class AutoFlushingObjectWriterTest {

    /**
     * Verify that a normal write invokes {@code writeObject} and {@code flush},
     * but does NOT invoke {@code reset} when the reset frequency has not been reached.
     */
    @Test
    public void testWriteInvokesWriteObjectAndFlush() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream realOos = new ObjectOutputStream(baos);
        ObjectOutputStream oosSpy = spy(realOos);

        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oosSpy, 5);
        String payload = "test-payload";

        writer.write(payload);

        // verify correct delegation
        verify(oosSpy, times(1)).writeObject(payload);
        verify(oosSpy, times(1)).flush();
        // reset should not have been called because counter (1) < resetFrequency (5)
        verify(oosSpy, never()).reset();
    }

    /**
     * Verify that the reset logic is executed exactly when the configured
     * {@code resetFrequency} is reached.
     */
    @Test
    public void testResetOccursWhenFrequencyReached() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oosSpy = spy(new ObjectOutputStream(baos));

        int resetFrequency = 3;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oosSpy, resetFrequency);

        // Perform three writes – the third one should trigger a reset
        writer.write("first");
        writer.write("second");
        writer.write("third");

        // writeObject and flush should have been called three times each
        verify(oosSpy, times(3)).writeObject(any());
        verify(oosSpy, times(3)).flush();

        // reset should have been called exactly once (after the third write)
        verify(oosSpy, times(1)).reset();
    }

    /**
     * When {@code resetFrequency} is {@code 1} the stream must be reset after
     * every write operation.
     */
    @Test
    public void testResetEveryWriteWhenFrequencyOne() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oosSpy = spy(new ObjectOutputStream(baos));

        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oosSpy, 1);

        writer.write("one");
        writer.write("two");
        writer.write("three");

        // Each write triggers a reset
        verify(oosSpy, times(3)).reset();
        verify(oosSpy, times(3)).writeObject(any());
        verify(oosSpy, times(3)).flush();
    }

    /**
     * Ensure that an {@link IOException} thrown by {@code writeObject}
     * propagates out of {@code AutoFlushingObjectWriter.write}.
     */
    @Test(expected = IOException.class)
    public void testWritePropagatesIOExceptionFromWriteObject() throws Exception {
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        doThrow(new IOException("writeObject failure")).when(mockOos).writeObject(any());

        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockOos, 5);
        writer.write("trigger-exception");
    }

    /**
     * Ensure that an {@link IOException} thrown by {@code flush}
     * propagates out of {@code AutoFlushingObjectWriter.write}.
     */
    @Test(expected = IOException.class)
    public void testWritePropagatesIOExceptionFromFlush() throws Exception {
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        // writeObject succeeds
        doNothing().when(mockOos).writeObject(any());
        // flush throws
        doThrow(new IOException("flush failure")).when(mockOos).flush();

        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockOos, 5);
        writer.write("trigger-flush-exception");
    }

    /**
     * Ensure that an {@link IOException} thrown by {@code reset}
     * (when the reset frequency is reached) propagates out of {@code write}.
     */
    @Test(expected = IOException.class)
    public void testWritePropagatesIOExceptionFromReset() throws Exception {
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);
        // Normal behaviour for writeObject and flush
        doNothing().when(mockOos).writeObject(any());
        doNothing().when(mockOos).flush();
        // Reset throws
        doThrow(new IOException("reset failure")).when(mockOos).reset();

        // resetFrequency = 1 forces reset on every call
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(mockOos, 1);
        writer.write("trigger-reset-exception");
    }

    /**
     * Additional sanity check: after a reset has occurred, the internal counter
     * should be cleared, allowing another reset after the next {@code resetFrequency}
     * writes. This test writes {@code resetFrequency * 2 + 1} times and verifies
     * that reset is called exactly two times.
     */
    @Test
    public void testCounterResetsAfterReset() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oosSpy = spy(new ObjectOutputStream(baos));

        int resetFrequency = 2;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oosSpy, resetFrequency);

        // Write 5 times: resets should happen after 2nd and 4th writes
        writer.write("a");
        writer.write("b"); // reset 1
        writer.write("c");
        writer.write("d"); // reset 2
        writer.write("e"); // no reset yet

        verify(oosSpy, times(5)).writeObject(any());
        verify(oosSpy, times(5)).flush();
        verify(oosSpy, times(2)).reset();
    }
}
