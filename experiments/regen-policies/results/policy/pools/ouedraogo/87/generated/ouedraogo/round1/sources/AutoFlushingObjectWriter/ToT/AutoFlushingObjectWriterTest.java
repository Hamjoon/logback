package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.ObjectOutputStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link AutoFlushingObjectWriter}.
 *
 * The suite covers:
 * <ul>
 *   <li>Typical usage – object is written, flushed and not reset before the threshold.</li>
 *   <li>Reset behaviour – the underlying {@link ObjectOutputStream} is reset after the configured {@code resetFrequency}.</li>
 *   <li>Edge cases – {@code resetFrequency} of 1 (reset on every write) and a frequency larger than the number of writes.</li>
 *   <li>Error scenario – propagation of {@link IOException} from the underlying stream.</li>
 * </ul>
 *
 * No external mocking frameworks are used; instead a tiny concrete subclass of
 * {@link ObjectOutputStream} records calls to {@code flush()} and {@code reset()}.
 */
public class AutoFlushingObjectWriterTest {

    /**
     * Helper {@link ObjectOutputStream} that records the number of times
     * {@code flush()} and {@code reset()} are invoked.
     */
    private static class RecordingObjectOutputStream extends ObjectOutputStream {
        private final ByteArrayOutputStream backing;
        private int flushCount = 0;
        private int resetCount = 0;

        RecordingObjectOutputStream(ByteArrayOutputStream backing) throws IOException {
            super(backing);
            this.backing = backing;
        }

        @Override
        public void flush() throws IOException {
            flushCount++;
            super.flush();
        }

        @Override
        public void reset() throws IOException {
            resetCount++;
            super.reset();
        }

        int getFlushCount() {
            return flushCount;
        }

        int getResetCount() {
            return resetCount;
        }

        byte[] getWrittenBytes() {
            return backing.toByteArray();
        }
    }

    /**
     * Helper {@link OutputStream} that always throws {@link IOException}
     * on any write operation – used to test exception propagation.
     */
    private static class ThrowingOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced failure");
        }
    }

    /*** 1. Typical write – object is serialized, flushed, no reset yet ***/
    @Test
    public void write_serializesObject_andFlushes_withoutReset() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        int resetFrequency = 5;                     // larger than number of writes in this test
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, resetFrequency);
        String payload = "test-payload";

        // Act
        writer.write(payload);

        // Assert
        // The object should be serialized – we simply verify that something was written.
        assertThat(ros.getWrittenBytes().length, greaterThan(0));

        // Exactly one flush must have happened.
        assertEquals(1, ros.getFlushCount());

        // No reset should have been triggered yet.
        assertEquals(0, ros.getResetCount());
    }

    /*** 2. Reset is triggered after reaching resetFrequency ***/
    @Test
    public void write_resetsStream_whenResetFrequencyReached() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        int resetFrequency = 3;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, resetFrequency);

        // Act – write exactly resetFrequency times
        writer.write("obj1");
        writer.write("obj2");
        writer.write("obj3");   // this call should cause a reset

        // Assert
        // After three writes we expect three flushes.
        assertEquals(3, ros.getFlushCount());

        // Exactly one reset must have occurred.
        assertEquals(1, ros.getResetCount());

        // The internal counter must have been reset, so a fourth write does NOT trigger another reset yet.
        writer.write("obj4");
        assertEquals(4, ros.getFlushCount());
        assertEquals(1, ros.getResetCount());
    }

    /*** 3. resetFrequency = 1 – reset on every write ***/
    @Test
    public void write_resetsOnEveryWrite_whenFrequencyIsOne() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 1);

        // Act
        writer.write("first");
        writer.write("second");
        writer.write("third");

        // Assert
        assertEquals(3, ros.getFlushCount());
        // One reset per write
        assertEquals(3, ros.getResetCount());
    }

    /*** 4. resetFrequency larger than number of writes – never resets ***/
    @Test
    public void write_neverResets_ifFrequencyNotReached() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        int resetFrequency = 10;
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, resetFrequency);

        // Act – only 4 writes, well below the threshold
        for (int i = 0; i < 4; i++) {
            writer.write(i);
        }

        // Assert
        assertEquals(4, ros.getFlushCount());
        assertEquals(0, ros.getResetCount());
    }

    /*** 5. write propagates IOException from the underlying stream ***/
    @Test(expected = IOException.class)
    public void write_propagatesIOException_fromUnderlyingStream() throws Exception {
        // Arrange – ObjectOutputStream that wraps a stream always throwing IOException
        ObjectOutputStream failingStream = new ObjectOutputStream(new ThrowingOutputStream());
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(failingStream, 5);

        // Act – this should throw IOException
        writer.write("will fail");
        // No further assertions – the test passes if the exception is thrown.
    }

    /*** 6. Writing a null reference is allowed and results in a serialized null ***/
    @Test
    public void write_allowsNullObject_andSerializesIt() throws Exception {
        // Arrange
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        RecordingObjectOutputStream ros = new RecordingObjectOutputStream(baos);
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(ros, 3);

        // Act
        writer.write(null);

        // Assert
        // The stream should contain the standard serialization header for a null object.
        // The exact byte pattern is defined by the Java serialization spec; we simply
        // verify that something was written and that flush happened once.
        assertThat(ros.getWrittenBytes().length, greaterThan(0));
        assertEquals(1, ros.getFlushCount());
        assertEquals(0, ros.getResetCount());
    }
}
