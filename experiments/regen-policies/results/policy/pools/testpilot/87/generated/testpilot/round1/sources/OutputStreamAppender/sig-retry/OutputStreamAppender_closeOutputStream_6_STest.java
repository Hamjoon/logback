package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Tests for the protected {@code closeOutputStream()} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_closeOutputStream_6_STest {

    /**
     * Subclass that exposes the protected {@code closeOutputStream()} method for testing.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        void exposeCloseOutputStream() {
            super.closeOutputStream();
        }
    }

    /**
     * OutputStream that tracks whether {@code close()} was called.
     */
    private static class TrackingOutputStream extends FilterOutputStream {
        boolean closed = false;

        TrackingOutputStream(OutputStream out) {
            super(out);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    /**
     * OutputStream whose {@code close()} always throws an {@link IOException}.
     */
    private static class FailingOutputStream extends OutputStream {
        @Override
        public void write(int b) throws IOException {
            // no‑op
        }

        @Override
        public void close() throws IOException {
            throw new IOException("simulated close failure");
        }
    }

    @Test
    public void testCloseOutputStream() {
        // ---------- Normal successful close ----------
        TestAppender appender = new TestAppender();
        TrackingOutputStream tracking = new TrackingOutputStream(new ByteArrayOutputStream());
        appender.setOutputStream(tracking);
        // ensure a status manager is present (required for error handling)
        appender.setStatusManager(new BasicStatusManager());

        // invoke the protected method via the subclass helper
        appender.exposeCloseOutputStream();

        // verify that the underlying stream was closed and the reference cleared
        assertTrue("OutputStream should have been closed", tracking.closed);
        assertNull("Appender's outputStream field should be cleared after close", appender.getOutputStream());

        // ---------- Error handling when close throws IOException ----------
        TestAppender errorAppender = new TestAppender();
        BasicStatusManager statusManager = new BasicStatusManager();
        errorAppender.setStatusManager(statusManager);
        errorAppender.setOutputStream(new FailingOutputStream());

        // invoke close – it should swallow the IOException and record an ErrorStatus
        errorAppender.exposeCloseOutputStream();

        // the outputStream reference should still be cleared even after failure
        assertNull("OutputStream reference should be cleared even after a close failure",
                errorAppender.getOutputStream());

        // verify that an ErrorStatus was added to the status manager
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertThat("An ErrorStatus should be recorded for the close failure",
                statuses, Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class)));

        // optionally, check the message contains the expected text
        boolean messageChecked = statuses.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("Failed to close output stream"));
        assertTrue("ErrorStatus message should mention failure to close output stream", messageChecked);
    }
}
