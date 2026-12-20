package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link AutoFlushingObjectWriter#write(Object)} method.
 * The test verifies that:
 * <ul>
 *   <li>The supplied object is written via {@code ObjectOutputStream.writeObject}</li>
 *   <li>The stream is flushed after writing</li>
 * </ul>
 */
public class AutoFlushingObjectWriter_write_1_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the internal ObjectOutputStream.
        ObjectOutputStream mockOos = mock(ObjectOutputStream.class);

        // Create a writer instance using the constructor that accepts an
        // ObjectOutputStream and a flush interval (the interval is irrelevant for
        // this test, so we pass 0).
        AutoFlushingObjectWriter writer = new AutoFlushingObjectWriter(
                new ObjectOutputStream(new ByteArrayOutputStream()), 0);

        // Inject the mock via reflection.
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
    }
}
