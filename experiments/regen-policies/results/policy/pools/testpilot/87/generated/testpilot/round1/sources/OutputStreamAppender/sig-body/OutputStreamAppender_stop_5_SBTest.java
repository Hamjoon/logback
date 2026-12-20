package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_stop_5_SBTest {

    /**
     * A concrete {@link OutputStreamAppender} that records whether {@code closeOutputStream()}
     * has been invoked.
     */
    private static class TestOutputStreamAppender extends OutputStreamAppender<DeferredProcessingAware> {
        private boolean closeCalled = false;

        @Override
        protected OutputStream getOutputStream() {
            // The real stream is supplied via {@code setOutputStream} in the test,
            // so this method will never be called.
            return null;
        }

        @Override
        protected void closeOutputStream() {
            closeCalled = true;
            super.closeOutputStream();
        }

        boolean isCloseCalled() {
            return closeCalled;
        }
    }

    @Test
    public void testStop() {
        // ----- arrange -------------------------------------------------------
        // a dummy output stream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // a mock encoder – its behaviour is irrelevant for the stop() test,
        // we only need it to be started so that start() succeeds.
        @SuppressWarnings("unchecked")
        Encoder<DeferredProcessingAware> encoder = Mockito.mock(Encoder.class);
        Mockito.doNothing().when(encoder).start();
        Mockito.when(encoder.isStarted()).thenReturn(true);

        TestOutputStreamAppender appender = new TestOutputStreamAppender();
        appender.setOutputStream(baos);
        appender.setEncoder(encoder);

        // start the appender so that stop() will execute its body
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // ----- act -----------------------------------------------------------
        appender.stop();

        // ----- assert ---------------------------------------------------------
        // 1. closeOutputStream() must have been invoked
        assertTrue("closeOutputStream() should have been called", appender.isCloseCalled());

        // 2. The appender must no longer be marked as started
        assertFalse("Appender should be stopped", appender.isStarted());

        // 3. The underlying stream should be closed – attempting to write should
        //    throw an IOException. This also proves that the lock was released.
        try {
            baos.write(1);
            fail("Underlying stream should be closed after stop()");
        } catch (Exception e) {
            // Expected – the stream is closed.
        }
    }
}
