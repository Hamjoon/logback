package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Tests for {@link AutoFlushingObjectWriter#write(Object)}.
 */
public class AutoFlushingObjectWriter_write_1_SBTest {

    /**
     * Verifies that {@code write(Object)} serialises the supplied object,
     * flushes the underlying stream and does not corrupt the data.
     */
    @Test
    public void testWrite() throws Exception {
        // A ByteArrayOutputStream that records whether flush() was called.
        class RecordingOutputStream extends ByteArrayOutputStream {
            boolean flushed = false;
            @Override
            public void flush() throws IOException {
                flushed = true;
                super.flush();
            }
        }

        RecordingOutputStream recordingOut = new RecordingOutputStream();

        // Wrap the recording stream in an ObjectOutputStream, as required by the
        // AutoFlushingObjectWriter constructor.
        ObjectOutputStream oos = new ObjectOutputStream(recordingOut);

        // AutoFlushingObjectWriter writes to the supplied ObjectOutputStream.
        // The second argument is the flush interval; using 1 forces a flush after
        // each write.
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(oos, 1);

        // The object to be written – must be Serializable.
        String original = "logback-test-string";

        // Perform the write operation.
        writer.write(original);

        // 1. The underlying stream must have been flushed.
        assertTrue("Underlying stream should have been flushed", recordingOut.flushed);

        // 2. Some bytes must have been written (i.e., the object was serialised).
        assertTrue("Serialized data should not be empty", recordingOut.size() > 0);

        // 3. The data written must be readable back to the original object.
        try (ObjectInputStream ois = new ObjectInputStream(
                new ByteArrayInputStream(recordingOut.toByteArray()))) {
            Object deserialized = ois.readObject();
            assertEquals("Deserialized object should equal the original", original, deserialized);
        }
    }
}
