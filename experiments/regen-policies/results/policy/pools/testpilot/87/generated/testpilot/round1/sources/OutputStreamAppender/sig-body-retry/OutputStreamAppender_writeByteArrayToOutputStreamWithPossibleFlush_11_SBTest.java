package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_SBTest {

    /**
     * Subclass that makes the protected method {@code writeByteArrayToOutputStreamWithPossibleFlush}
     * accessible for testing and allows injection of a mock {@link OutputStream} and the
     * {@code immediateFlush} flag via reflection (the fields are private in the
     * upstream {@link OutputStreamAppender} implementation).
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {

        TestableOutputStreamAppender(OutputStream os, boolean immediateFlush) {
            // the superclass does not expose setters for these fields, so we set them via reflection
            try {
                Field outputStreamField = OutputStreamAppender.class.getDeclaredField("outputStream");
                outputStreamField.setAccessible(true);
                outputStreamField.set(this, os);

                Field immediateFlushField = OutputStreamAppender.class.getDeclaredField("immediateFlush");
                immediateFlushField.setAccessible(true);
                immediateFlushField.set(this, immediateFlush);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Failed to initialise TestableOutputStreamAppender", e);
            }
        }

        void invokeWrite(byte[] bytes) throws IOException {
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        // --- Scenario 1: immediateFlush == true (flush should be called) ---
        OutputStream mockOs1 = mock(OutputStream.class);
        TestableOutputStreamAppender appenderFlush = new TestableOutputStreamAppender(mockOs1, true);
        byte[] data = new byte[] { 10, 20, 30 };
        appenderFlush.invokeWrite(data);

        // verify write(byte[]) was invoked once with the exact array
        verify(mockOs1, times(1)).write(data);
        // verify flush() was invoked because immediateFlush is true
        verify(mockOs1, times(1)).flush();

        // --- Scenario 2: immediateFlush == false (flush should NOT be called) ---
        OutputStream mockOs2 = mock(OutputStream.class);
        TestableOutputStreamAppender appenderNoFlush = new TestableOutputStreamAppender(mockOs2, false);
        appenderNoFlush.invokeWrite(data);

        // verify write(byte[]) was invoked once
        verify(mockOs2, times(1)).write(data);
        // verify flush() was never invoked
        verify(mockOs2, never()).flush();
    }
}
