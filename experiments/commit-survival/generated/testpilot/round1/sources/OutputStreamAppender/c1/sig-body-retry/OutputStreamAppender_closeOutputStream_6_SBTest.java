package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code closeOutputStream()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_closeOutputStream_6_SBTest {

    @Test
    public void testCloseOutputStream() throws Exception {
        // -----------------------------------------------------------------
        // Set up a testable appender with a concrete encoder and a mock stream.
        // -----------------------------------------------------------------
        TestableOutputStreamAppender<Object> appender = new TestableOutputStreamAppender<>();
        Context ctx = new ContextBase();
        appender.setContext(ctx);               // needed for the StatusManager

        TestEncoder encoder = new TestEncoder();
        appender.setEncoder(encoder);

        OutputStream goodOs = Mockito.mock(OutputStream.class);
        appender.setOutputStream(goodOs);

        // --------------------------------------------------------------
        // Normal close: encoder.close() and stream.close() should be called,
        // and the internal outputStream field must become null.
        // --------------------------------------------------------------
        appender.callCloseOutputStream();

        // verify stream close was invoked
        Mockito.verify(goodOs, Mockito.times(1)).close();
        // verify encoder close was invoked
        assertTrue("Encoder should have been closed", encoder.isClosed());

        // internal outputStream must be cleared
        Field osField = OutputStreamAppender.class.getDeclaredField("outputStream");
        osField.setAccessible(true);
        assertNull("outputStream should be cleared after close", osField.get(appender));

        // -----------------------------------------------------------------
        // Exception path: make the stream throw IOException on close.
        // The encoder must still be closed and an ErrorStatus must be added.
        // -----------------------------------------------------------------
        OutputStream badOs = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(badOs).close();
        appender.setOutputStream(badOs);

        // use a fresh encoder instance for the second part
        TestEncoder encoder2 = new TestEncoder();
        appender.setEncoder(encoder2);

        appender.callCloseOutputStream();

        // encoder must still be closed even though the stream threw
        assertTrue("Encoder should have been closed even after stream exception", encoder2.isClosed());

        // Verify that an ErrorStatus was recorded
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus should be present", statuses, hasItem(instanceOf(ErrorStatus.class)));

        ErrorStatus errorStatus = (ErrorStatus) statuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("ErrorStatus should not be null", errorStatus);
        assertThat(errorStatus.getMessage(),
                containsString("Could not close output stream for OutputStreamAppender."));
    }

    /**
     * Simple concrete subclass that exposes the protected {@code closeOutputStream()}
     * method for testing.
     */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        void callCloseOutputStream() {
            super.closeOutputStream();
        }
    }

    /**
     * Minimal Encoder implementation that records whether {@code close()} was called.
     */
    private static class TestEncoder implements Encoder<Object> {

        private boolean closed = false;

        @Override
        public void init(OutputStream os) {
            // no‑op
        }

        @Override
        public void doEncode(Object event) throws IOException {
            // no‑op
        }

        @Override
        public void close() {
            closed = true;
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        boolean isClosed() {
            return closed;
        }
    }
}
