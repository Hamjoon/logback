package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import ch.qos.logback.core.Context;

/**
 * Tests the protected {@code subAppend(E)} method of {@link OutputStreamAppender}.
 * The test verifies three behaviours in a single {@code @Test} method:
 * <ul>
 *   <li>When the appender is not started, {@code subAppend} does nothing.</li>
 *   <li>When started, it invokes {@code writeOut} and, if the event implements
 *       {@link DeferredProcessingAware}, calls {@code prepareForDeferredProcessing}.</li>
 *   <li>If {@code writeOut} throws an {@link IOException}, the appender stops and
 *       records an {@link ErrorStatus}.</li>
 * </ul>
 */
public class OutputStreamAppender_subAppend_12_SBDTest {

    /** Simple event that records whether deferred processing was prepared. */
    private static class TestEvent implements DeferredProcessingAware {
        boolean prepared = false;
        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    /** Minimal concrete appender that lets us observe calls to {@code writeOut}. */
    private static class TestAppender extends OutputStreamAppender<Object> {
        boolean writeCalled = false;
        boolean throwIOException = false;

        @Override
        protected void writeOut(Object event) throws IOException {
            writeCalled = true;
            if (throwIOException) {
                throw new IOException("simulated failure");
            }
        }
    }

    /** Very small Encoder implementation that does nothing but reports as started. */
    private static class DummyEncoder implements Encoder<Object> {
        private boolean started = false;
        private OutputStream outputStream;

        @Override
        public void init(OutputStream os) {
            this.outputStream = os;
        }

        @Override
        public void close() {
            // no-op
        }

        @Override
        public void doEncode(Object event) throws IOException {
            // no-op – we don't actually write anything
        }

        @Override
        public void setContext(Context context) {
            // no-op
        }

        @Override
        public void setImmediateFlush(boolean immediateFlush) {
            // no-op
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }
    }

    @Test
    public void testSubAppend() {
        // --------------------------------------------------------------------
        // 1. subAppend must do nothing when the appender is not started.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender(); // not started
        // OutputStreamAppender requires a non‑null encoder to start successfully.
        appender.setEncoder(new DummyEncoder());

        TestEvent event = new TestEvent();

        appender.subAppend(event);
        assertFalse("writeOut must not be called when appender is not started", appender.writeCalled);
        assertFalse("Deferred processing must not be prepared when not started", event.prepared);

        // --------------------------------------------------------------------
        // 2. When started, subAppend must invoke writeOut and prepare deferred processing.
        // --------------------------------------------------------------------
        appender.start(); // puts the appender into the started state
        appender.subAppend(event);
        assertTrue("writeOut should be called after start()", appender.writeCalled);
        assertTrue("Deferred processing should be prepared", event.prepared);

        // Reset flags for the next scenario
        appender.writeCalled = false;
        event.prepared = false;

        // --------------------------------------------------------------------
        // 3. If writeOut throws IOException, the appender must stop and log an ErrorStatus.
        // --------------------------------------------------------------------
        appender.throwIOException = true;
        appender.subAppend(event);

        // The appender should have stopped
        assertFalse("Appender must stop after IOException", appender.isStarted());

        // An ErrorStatus should have been added to the status manager
        List<ch.qos.logback.core.status.Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        assertThat("An ErrorStatus must be present after IOException",
                statusList, Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class)));

        // Verify the message of the ErrorStatus (optional but strengthens the test)
        boolean messageMatches = statusList.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("IO failure in appender"));
        assertTrue("ErrorStatus message should contain 'IO failure in appender'", messageMatches);
    }
}
