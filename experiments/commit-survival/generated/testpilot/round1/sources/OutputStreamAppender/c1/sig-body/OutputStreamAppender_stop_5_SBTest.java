package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.OutputStream;

/**
 * Tests the {@code stop()} method of {@link OutputStreamAppender}.
 * The test verifies both the early‑return path (when the appender is not started)
 * and the normal shutdown path (when it is started). It checks that the output
 * stream is closed, that the internal {@code closeOutputStream()} hook is invoked,
 * and that the appender's started flag is cleared.
 */
public class OutputStreamAppender_stop_5_SBTest {

    // A concrete subclass that records whether closeOutputStream() was invoked.
    private static class TestableOutputStreamAppender extends OutputStreamAppender<Object> {
        boolean closeCalled = false;

        @Override
        protected void closeOutputStream() {
            closeCalled = true;
            super.closeOutputStream();
        }
    }

    @Test
    public void testStop() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the underlying OutputStream so we can verify close() is called.
        OutputStream mockStream = Mockito.mock(OutputStream.class);

        // Mock a minimal Encoder – only init() is required for start().
        @SuppressWarnings("unchecked")
        Encoder<Object> mockEncoder = (Encoder<Object>) Mockito.mock(Encoder.class);
        Mockito.doNothing().when(mockEncoder).init(Mockito.any(OutputStream.class));

        // Create the testable appender and inject the mocks.
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender();
        appender.setOutputStream(mockStream);
        appender.setEncoder(mockEncoder);

        // ----- Act & Assert: not started ------------------------------------
        // When the appender has never been started, stop() should return
        // without touching the stream or invoking closeOutputStream().
        appender.stop();
        assertFalse("closeOutputStream should not be called when not started", appender.closeCalled);
        Mockito.verify(mockStream, Mockito.never()).close();

        // ----- Act: start the appender ---------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // ----- Act & Assert: normal stop ------------------------------------
        appender.stop();

        // closeOutputStream() must have been invoked.
        assertTrue("closeOutputStream should be called after a started stop()", appender.closeCalled);
        // The underlying OutputStream must have been closed.
        Mockito.verify(mockStream, Mockito.times(1)).close();
        // The appender must no longer be marked as started.
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
