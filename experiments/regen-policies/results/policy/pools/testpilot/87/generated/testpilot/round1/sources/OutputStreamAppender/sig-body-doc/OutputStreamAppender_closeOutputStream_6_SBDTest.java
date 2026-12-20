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
        void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }

        OutputStream getOutputStream() {
            return this.outputStream;
        }

        void callCloseOutputStream() {
            super.closeOutputStream();
        }

        @Override
        protected void encoderClose() {
            // delegate to the super implementation (which calls encoder.close())
            super.encoderClose();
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

        appender.setOutputStream(mockOs);
        appender.setEncoder(mockEncoder);

        // ----- act -----------------------------------------------------------
        appender.callCloseOutputStream();

        // ----- assert ---------------------------------------------------------
        // encoder should be closed
        Mockito.verify(mockEncoder).close();

        // underlying stream should be closed
        Mockito.verify(mockOs).close();

        // the field should be cleared
        assertNull("outputStream must be cleared after close", appender.getOutputStream());

        // no error status should have been added
        StatusManager sm = appender.getStatusManager();
        assertTrue("No error status expected", sm.getCopyOfStatusList().isEmpty());
    }
}
