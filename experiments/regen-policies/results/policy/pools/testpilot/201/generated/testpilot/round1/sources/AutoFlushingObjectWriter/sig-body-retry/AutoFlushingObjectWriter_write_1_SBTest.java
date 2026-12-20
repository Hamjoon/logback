package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Tests the {@link AutoFlushingObjectWriter#write(Object)} method.
 * The test verifies that:
 * <ul>
 *   <li>The object is correctly serialized to the underlying stream.</li>
 *   <li>The {@code preventMemoryLeak()} hook is invoked.</li>
 *   <li>The stream is flushed (indirectly verified by the ability to deserialize the written object).</li>
 * </ul>
 */
public class AutoFlushingObjectWriter_write_1_SBTest {

    /**
     * A concrete subclass that records whether {@code preventMemoryLeak()} was called.
     */
    private static class TestWriter extends AutoFlushingObjectWriter {
        private boolean leakPrevented = false;

        TestWriter(ObjectOutputStream oos, int bufferSize) {
            super(oos, bufferSize);
        }

        @Override
        protected void preventMemoryLeak() {
            leakPrevented = true;
        }

        boolean isLeakPrevented() {
            return leakPrevented;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange: a byte array output stream to capture the serialized data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);

        // Create a test writer that records whether preventMemoryLeak() was called
        TestWriter writer = new TestWriter(oos, 0);

        // A simple serializable payload
        String payload = "logback-test-payload";

        // Act: write the payload
        writer.write(payload);

        // Assert: preventMemoryLeak() must have been invoked
        assertTrue("preventMemoryLeak() should have been called", writer.isLeakPrevented());

        // The underlying stream must contain data (i.e., it was flushed)
        assertTrue("The output stream should contain serialized data", baos.size() > 0);

        // Deserialize the data and verify it matches the original payload
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Object deserialized = ois.readObject();
            assertEquals("Deserialized object should equal the original payload", payload, deserialized);
        }
    }
}
