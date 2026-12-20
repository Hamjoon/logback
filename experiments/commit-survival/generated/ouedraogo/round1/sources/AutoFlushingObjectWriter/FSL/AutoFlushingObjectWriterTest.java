package ch.qos.logback.core.net;

import java.io.IOException;
import java.io.ObjectOutputStream;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.InOrder;
import org.mockito.Mockito;

/**
 * Unit tests for {@link AutoFlushingObjectWriter}.
 *
 * The tests verify that:
 * <ul>
 *   <li>the wrapped {@link ObjectOutputStream} receives {@code writeObject} and {@code flush}
 *       for every {@code write} call.</li>
 *   <li>the {@code reset} method is invoked exactly when the configured {@code resetFrequency}
 *       is reached.</li>
 *   <li>the internal write counter is correctly reset after a {@code reset}.</li>
 *   <li>IOExceptions from the underlying stream are propagated and do not cause
 *       additional calls (e.g., {@code flush} or {@code reset}).</li>
 *   <li>edge‑cases such as a zero or negative {@code resetFrequency} behave as per the
 *       implementation (they trigger a reset on every write).</li>
 * </ul>
 *
 * The tests use Mockito to create a mock {@link ObjectOutputStream}.  No
 * subclassing or mocking of Logback classes is performed, complying with the
 * given constraints.
 */
public class AutoFlushingObjectWriterTest {

    /** Helper to create a writer with a mock stream. */
    private static class WriterWithMock {
        final ObjectOutputStream mockStream = Mockito.mock(ObjectOutputStream.class);
        final AutoFlushingObjectWriter writer;

        WriterWithMock(int resetFrequency) {
            this.writer = new AutoFlushingObjectWriter(mockStream, resetFrequency);
        }
    }

    @Test
    public void write_callsWriteObjectAndFlush_withoutReset_whenBelowThreshold() throws Exception {
        WriterWithMock w = new WriterWithMock(5); // high threshold
        String payload = "test-payload";

        w.writer.write(payload);

        // Verify ordering: writeObject -> flush (reset must not be called)
        InOrder inOrder = Mockito.inOrder(w.mockStream);
        inOrder.verify(w.mockStream).writeObject(payload);
        inOrder.verify(w.mockStream).flush();
        Mockito.verify(w.mockStream, Mockito.never()).reset();
    }

    @Test
    public void reset_isInvokedExactlyAtConfiguredFrequency() throws Exception {
        final int frequency = 3;
        WriterWithMock w = new WriterWithMock(frequency);

        // Write (frequency) times – the third call should trigger a reset.
        for (int i = 1; i <= frequency; i++) {
            w.writer.write("obj-" + i);
        }

        // Verify three writeObject calls and three flushes
        Mockito.verify(w.mockStream, Mockito.times(frequency)).writeObject(Mockito.any());
        Mockito.verify(w.mockStream, Mockito.times(frequency)).flush();

        // Exactly one reset call after the third write
        Mockito.verify(w.mockStream, Mockito.times(1)).reset();
    }

    @Test
    public void reset_occursMultipleTimes_whenManyWritesExceedFrequency() throws Exception {
        final int frequency = 3;
        final int totalWrites = 7; // 7 / 3 = 2 full cycles, remainder 1
        WriterWithMock w = new WriterWithMock(frequency);

        for (int i = 0; i < totalWrites; i++) {
            w.writer.write("obj-" + i);
        }

        // Expected resets = floor(totalWrites / frequency)
        int expectedResets = totalWrites / frequency;
        Mockito.verify(w.mockStream, Mockito.times(expectedResets)).reset();

        // Verify total writeObject & flush counts
        Mockito.verify(w.mockStream, Mockito.times(totalWrites)).writeObject(Mockito.any());
        Mockito.verify(w.mockStream, Mockito.times(totalWrites)).flush();
    }

    @Test
    public void write_propagatesIOException_fromWriteObject() throws Exception {
        WriterWithMock w = new WriterWithMock(2);
        IOException writeEx = new IOException("writeObject failed");
        Mockito.doThrow(writeEx).when(w.mockStream).writeObject(Mockito.any());

        try {
            w.writer.write("will-fail");
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertSame("Exception should be the one thrown by writeObject", writeEx, e);
        }

        // flush and reset must not be called because writeObject already failed
        Mockito.verify(w.mockStream, Mockito.never()).flush();
        Mockito.verify(w.mockStream, Mockito.never()).reset();
    }

    @Test
    public void write_propagatesIOException_fromFlush() throws Exception {
        WriterWithMock w = new WriterWithMock(2);
        IOException flushEx = new IOException("flush failed");
        // writeObject succeeds
        Mockito.doNothing().when(w.mockStream).writeObject(Mockito.any());
        // flush throws
        Mockito.doThrow(flushEx).when(w.mockStream).flush();

        try {
            w.writer.write("payload");
            fail("Expected IOException from flush");
        } catch (IOException e) {
            assertSame(flushEx, e);
        }

        // reset must not be called because flush failed before preventMemoryLeak()
        Mockito.verify(w.mockStream, Mockito.never()).reset();
    }

    @Test
    public void zeroResetFrequency_triggersResetOnEveryWrite() throws Exception {
        WriterWithMock w = new WriterWithMock(0); // zero means every write triggers reset
        int writes = 4;

        for (int i = 0; i < writes; i++) {
            w.writer.write("obj-" + i);
        }

        // reset called for each write
        Mockito.verify(w.mockStream, Mockito.times(writes)).reset();

        // writeObject and flush also called for each write
        Mockito.verify(w.mockStream, Mockito.times(writes)).writeObject(Mockito.any());
        Mockito.verify(w.mockStream, Mockito.times(writes)).flush();
    }

    @Test
    public void negativeResetFrequency_alwaysResets() throws Exception {
        WriterWithMock w = new WriterWithMock(-1); // negative behaves like zero (always true)
        int writes = 3;

        for (int i = 0; i < writes; i++) {
            w.writer.write("obj-" + i);
        }

        // reset called for each write
        Mockito.verify(w.mockStream, Mockito.times(writes)).reset();

        // verify writeObject and flush as well
        Mockito.verify(w.mockStream, Mockito.times(writes)).writeObject(Mockito.any());
        Mockito.verify(w.mockStream, Mockito.times(writes)).flush();
    }

    @Test
    public void writerHandlesNullObjectGracefully() throws Exception {
        WriterWithMock w = new WriterWithMock(5);
        w.writer.write(null); // ObjectOutputStream accepts null

        Mockito.verify(w.mockStream).writeObject(null);
        Mockito.verify(w.mockStream).flush();
        Mockito.verify(w.mockStream, Mockito.never()).reset();
    }
}
