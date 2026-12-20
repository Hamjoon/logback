package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_setOutputStream_8_SBTest {

    // Simple OutputStream that records whether close() was invoked
    private static class TestOutputStream extends OutputStream {
        boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            // no‑op
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    /**
     * Minimal Encoder implementation that records calls to {@code init(OutputStream)}.
     */
    private static class RecordingEncoder implements Encoder<DeferredProcessingAware> {

        int initCallCount = 0;
        OutputStream lastInitStream = null;

        @Override
        public void init(OutputStream os) {
            initCallCount++;
            lastInitStream = os;
        }

        @Override
        public void doEncode(DeferredProcessingAware event) throws IOException {
            // no‑op for the test
        }

        @Override
        public void close() throws IOException {
            // no‑op for the test
        }

        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void setContext(ContextBase context) {
            // no‑op for the test
        }
    }

    @Test
    public void testSetOutputStream() throws Exception {
        // Create a recording encoder
        RecordingEncoder encoder = new RecordingEncoder();

        // Create the appender and wire the encoder
        OutputStreamAppender<DeferredProcessingAware> appender = new OutputStreamAppender<>();
        appender.setContext(new ContextBase());
        appender.setEncoder(encoder);

        // First output stream (appender not started yet)
        TestOutputStream firstStream = new TestOutputStream();
        appender.setOutputStream(firstStream);

        // No init should have happened because the appender is not started
        assertEquals("Encoder.init should not be called before appender.start()", 0, encoder.initCallCount);

        // Start the appender – this should trigger encoder.init for the already‑set stream
        appender.start();
        assertEquals("Encoder.init should be called once after start()", 1, encoder.initCallCount);
        assertSame("Encoder.init should receive the first stream", firstStream, encoder.lastInitStream);

        // Reset the encoder's counters for the next phase
        encoder.initCallCount = 0;
        encoder.lastInitStream = null;

        // Second output stream – appender is already started
        TestOutputStream secondStream = new TestOutputStream();
        appender.setOutputStream(secondStream);

        // The first stream must have been closed
        assertTrue("First stream should be closed after setOutputStream", firstStream.closed);
        // The second stream must be the current one (verified by encoder.init argument)
        assertEquals("Encoder.init should be called once for the second stream", 1, encoder.initCallCount);
        assertSame("Encoder.init should receive the second stream", secondStream, encoder.lastInitStream);
        // No extra closes should have happened on the second stream yet
        assertFalse("Second stream should not be closed yet", secondStream.closed);
    }
}
