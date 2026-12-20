package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link AutoFlushingObjectWriter#write(Object)} method.
 * The test verifies that:
 * <ul>
 *   <li>The supplied object is written via {@code ObjectOutputStream.writeObject}</li>
 *   <li>The stream is flushed after writing</li>
 *   <li>The {@code preventMemoryLeak()} hook is invoked</li>
 * </ul>
 */
public class AutoFlushingObjectWriter_write_1_SBTest {

    /**
     * A concrete subclass that exposes the {@code preventMemoryLeak} hook
     * so we can observe whether it has been called.
     */
    private static class TestableAutoFlushingObjectWriter extends AutoFlushingObjectWriter {
        boolean preventMemoryLeakCalled = false;

        TestableAutoFlushingObjectWriter() throws IOException {
            // The super‑class constructor expects an OutputStream; we give it a dummy.
            super(new java.io.ByteArrayOutputStream());
        }

        @Override
        protected void preventMemoryLeak() {
            preventMemoryLeakCalled = true;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the internal ObjectOutputStream.
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);

        // Create the writer instance and inject the mock via reflection.
        TestableAutoFlushingObjectWriter writer = new TestableAutoFlushingObjectWriter();

        // The field name in AutoFlushingObjectWriter is "objectOutputStream".
        Field oosField = AutoFlushingObjectWriter.class.getDeclaredField("objectOutputStream");
        oosField.setAccessible(true);
        oosField.set(writer, mockOos);

        String payload = "sample payload";

        // Act ----------------------------------------------------------------
        writer.write(payload);

        // Assert -------------------------------------------------------------
        // Verify that the object was written.
        verify(mockOos, times(1)).writeObject(payload);
        // Verify that the stream was flushed.
        verify(mockOos, times(1)).flush();
        // Verify that preventMemoryLeak() was invoked.
        assertTrue("preventMemoryLeak should have been called", writer.preventMemoryLeakCalled);
    }
}
