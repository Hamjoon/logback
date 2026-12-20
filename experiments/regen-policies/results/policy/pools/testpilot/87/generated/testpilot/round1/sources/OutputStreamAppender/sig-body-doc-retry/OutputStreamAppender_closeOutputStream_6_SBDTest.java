package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_closeOutputStream_6_SBDTest {

    /**
     * A concrete subclass that exposes the protected members of {@link OutputStreamAppender}
     * so that they can be manipulated and inspected from the test.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {

        /** flag that records whether {@link #encoderClose()} was invoked */
        private boolean encoderCloseInvoked = false;

        /** expose the protected {@code closeOutputStream()} for the test */
        void callCloseOutputStream() {
            super.closeOutputStream();
        }

        /** expose the protected {@code getOutputStream()} for the test */
        @Override
        public OutputStream getOutputStream() {
            return super.getOutputStream();
        }

        /** expose the protected {@code setOutputStream(OutputStream)} for the test */
        @Override
        public void setOutputStream(OutputStream os) {
            super.setOutputStream(os);
        }

        /** intercept the encoder close logic so we can verify it without relying on the
         *  {@link Encoder} interface having a {@code close()} method. */
        @Override
        protected void encoderClose() {
            encoderCloseInvoked = true;
        }

        /** helper for the assertions */
        boolean isEncoderCloseInvoked() {
            return encoderCloseInvoked;
        }
    }

    @Test
    public void testCloseOutputStream() {
        // ----- arrange -------------------------------------------------------
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
        appender.setContext(new ContextBase());               // needed for status handling

        OutputStream mockOs = Mockito.mock(OutputStream.class);
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = Mockito.mock(Encoder.class);

        // use the public setters provided by OutputStreamAppender
        appender.setOutputStream(mockOs);
        appender.setEncoder(mockEncoder);

        // ----- act -----------------------------------------------------------
        appender.callCloseOutputStream();

        // ----- assert ---------------------------------------------------------
        // encoderClose() should have been invoked
        assertTrue("encoderClose() must be called", appender.isEncoderCloseInvoked());

        // underlying stream should be closed
        Mockito.verify(mockOs).close();

        // the outputStream field must be cleared (null) after close
        assertNull("outputStream must be cleared after close", appender.getOutputStream());

        // no error status should have been added
        StatusManager sm = appender.getStatusManager();
        assertTrue("No error status expected", sm.getCopyOfStatusList().isEmpty());
    }
}
