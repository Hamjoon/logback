package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#encoderClose()}.
 */
public class OutputStreamAppender_encoderClose_7_STest {

    /**
     * Simple {@link Encoder} implementation that can be instructed to throw an {@link IOException}
     * when {@code close()} is invoked.
     */
    private static class TestEncoder implements Encoder<Object> {

        private boolean closed = false;
        private boolean throwOnClose = false;

        void setThrowOnClose(boolean flag) {
            this.throwOnClose = flag;
        }

        boolean isClosed() {
            return closed;
        }

        @Override
        public void init(OutputStream os) throws IOException {
            // no‑op for the test
        }

        @Override
        public void doEncode(Object event) throws IOException {
            // no‑op for the test
        }

        @Override
        public void close() throws IOException {
            closed = true;
            if (throwOnClose) {
                throw new IOException("boom");
            }
        }
    }

    /**
     * Exposes the protected {@code encoderClose()} method of {@link OutputStreamAppender}.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        void callEncoderClose() {
            super.encoderClose();
        }
    }

    /**
     * Verifies that {@code encoderClose()} invokes {@code Encoder#close()} and,
     * when an {@link IOException} is thrown, registers an {@link ErrorStatus}
     * in the appender's {@link BasicStatusManager}.
     */
    @Test
    public void testEncoderClose() throws Exception {
        // --------------------------------------------------------------------
        // Setup a test appender that exposes the protected encoderClose() method.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Provide a Context with a BasicStatusManager so we can inspect statuses.
        ContextBase context = new ContextBase();
        BasicStatusManager statusManager = new BasicStatusManager();
        context.setStatusManager(statusManager);
        appender.setContext(context);

        // --------------------------------------------------------------------
        // 1) Normal flow – encoder.close() should be called exactly once.
        // --------------------------------------------------------------------
        TestEncoder encoder = new TestEncoder();
        appender.setEncoder(encoder);

        appender.callEncoderClose();

        assertTrue("Encoder should have been closed", encoder.isClosed());
        assertTrue("No error status should be recorded on successful close",
                statusManager.getCopyOfStatusList().isEmpty());

        // --------------------------------------------------------------------
        // 2) Exceptional flow – encoder.close() throws IOException.
        //    An ErrorStatus must be added to the status manager.
        // --------------------------------------------------------------------
        // Prepare a fresh encoder that will throw on close().
        TestEncoder failingEncoder = new TestEncoder();
        failingEncoder.setThrowOnClose(true);
        appender.setEncoder(failingEncoder);

        // Clear any previously recorded statuses.
        statusManager.clear();

        appender.callEncoderClose();

        // Verify that close() was attempted and the flag is set.
        assertTrue("Encoder should have attempted to close (even if it failed)",
                failingEncoder.isClosed());

        // Verify that an ErrorStatus was recorded.
        assertThat("An ErrorStatus should be present after IOException",
                statusManager.getCopyOfStatusList(),
                hasItem(isA(ErrorStatus.class)));

        // Further assert that the message contains the expected text.
        Status recorded = statusManager.getCopyOfStatusList().get(0);
        assertThat(recorded.getMessage(), containsString("Failed to close encoder"));
    }
}
