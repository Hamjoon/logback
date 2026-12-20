package ch.qos.logback.core;

import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_12_SBDTest {

    /**
     * Concrete subclass that exposes the protected method for testing.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        void callWrite(byte[] bytes) throws IOException {
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = OutputStreamAppender.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        final byte[] payload = new byte[]{10, 20, 30};

        // -------------------------------------------------
        // Scenario 1: immediateFlush == true  → flush() must be called
        // -------------------------------------------------
        OutputStream mockOutFlush = mock(OutputStream.class);
        TestAppender appenderFlush = new TestAppender();

        // set the private fields of OutputStreamAppender
        setPrivateField(appenderFlush, "outputStream", mockOutFlush);
        setPrivateField(appenderFlush, "immediateFlush", true);

        appenderFlush.callWrite(payload);

        // verify that write(byte[]) was invoked with the exact payload
        verify(mockOutFlush, times(1)).write(eq(payload));
        // verify that flush() was invoked because immediateFlush is true
        verify(mockOutFlush, times(1)).flush();

        // -------------------------------------------------
        // Scenario 2: immediateFlush == false → flush() must NOT be called
        // -------------------------------------------------
        OutputStream mockOutNoFlush = mock(OutputStream.class);
        TestAppender appenderNoFlush = new TestAppender();

        setPrivateField(appenderNoFlush, "outputStream", mockOutNoFlush);
        setPrivateField(appenderNoFlush, "immediateFlush", false);

        appenderNoFlush.callWrite(payload);

        verify(mockOutNoFlush, times(1)).write(eq(payload));
        // flush must never be called when immediateFlush is false
        verify(mockOutNoFlush, never()).flush();
    }
}
