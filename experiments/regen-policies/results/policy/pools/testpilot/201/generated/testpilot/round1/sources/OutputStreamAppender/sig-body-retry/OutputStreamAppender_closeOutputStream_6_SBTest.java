package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class OutputStreamAppender_closeOutputStream_6_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code closeOutputStream},
     * {@code encoderClose} and the {@code outputStream} field for testing.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {

        boolean encoderClosed = false;

        /** expose encoderClose so we can detect its invocation */
        @Override
        protected void encoderClose() {
            encoderClosed = true;
        }

        /** public wrapper that calls the protected method under test */
        public void invokeCloseOutputStream() {
            super.closeOutputStream();
        }

        /** helper to set the private {@code outputStream} field via reflection */
        public void setOutputStream(OutputStream os) {
            try {
                Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
                f.setAccessible(true);
                f.set(this, os);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        /** helper to read the private {@code outputStream} field via reflection */
        public OutputStream getOutputStream() {
            try {
                Field f = OutputStreamAppender.class.getDeclaredField("outputStream");
                f.setAccessible(true);
                return (OutputStream) f.get(this);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        /** we do not need a real encoder for this test */
        @Override
        public void start() {
            // no‑op to avoid context initialisation
        }
    }

    @Test
    public void testCloseOutputStream() throws IOException {
        // ---------- scenario 1 : outputStream is non‑null ----------
        TestAppender appender = new TestAppender();

        // mock OutputStream to verify close() is called
        OutputStream mockOs = Mockito.mock(OutputStream.class);
        appender.setOutputStream(mockOs);

        // invoke the method under test
        appender.invokeCloseOutputStream();

        // encoderClose() must have been executed
        assertTrue("encoderClose should have been called", appender.encoderClosed);
        // the underlying stream must be closed
        Mockito.verify(mockOs, Mockito.times(1)).close();
        // the field must be cleared
        assertNull("outputStream should be set to null after closing", appender.getOutputStream());

        // ---------- scenario 2 : outputStream is already null ----------
        // reset flag
        appender.encoderClosed = false;

        // invoke again – nothing should happen, no exception, encoderClose not called
        appender.invokeCloseOutputStream();

        assertFalse("encoderClose must NOT be called when outputStream is null", appender.encoderClosed);
        // no additional interactions with the mock stream
        Mockito.verifyNoMoreInteractions(mockOs);
    }
}
