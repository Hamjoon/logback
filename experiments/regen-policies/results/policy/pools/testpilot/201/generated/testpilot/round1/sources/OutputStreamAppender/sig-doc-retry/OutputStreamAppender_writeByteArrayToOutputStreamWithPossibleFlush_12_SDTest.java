package ch.qos.logback.core;

import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_12_SDTest {

    /**
     * A minimal concrete implementation of {@link OutputStreamAppender} so that we can
     * instantiate it and invoke the protected {@code writeByteArrayToOutputStreamWithPossibleFlush}
     * method.
     */
    private static class TestAppender extends OutputStreamAppender<DeferredProcessingAware> {
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        protected void append(DeferredProcessingAware eventObject) { /* no‑op */ }
    }

    /**
     * Simple {@link OutputStream} wrapper that records how many times {@code write}
     * and {@code flush} are invoked while delegating the actual work to a
     * {@link ByteArrayOutputStream}.
     */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate;
        private int writeCalls = 0;
        private int flushCalls = 0;

        RecordingOutputStream(ByteArrayOutputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public void write(int b) throws IOException {
            writeCalls++;
            delegate.write(b);
        }

        @Override
        public void write(byte[] b) throws IOException {
            writeCalls++;
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            writeCalls++;
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            flushCalls++;
            delegate.flush();
        }

        int getWriteCalls() {
            return writeCalls;
        }

        int getFlushCalls() {
            return flushCalls;
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws IOException {
        // Underlying byte buffer that will hold the data.
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        // Wrapper that records interactions.
        RecordingOutputStream recordingOut = new RecordingOutputStream(realOut);

        // Create the appender and inject the recording output stream.
        TestAppender appender = new TestAppender();
        appender.setOutputStream(recordingOut);

        // --------------------------------------------------------------------
        // Scenario 1: immediateFlush = true  →  flush() must be invoked.
        // --------------------------------------------------------------------
        appender.setImmediateFlush(true);
        byte[] payload1 = "first".getBytes(StandardCharsets.UTF_8);
        appender.writeByteArrayToOutputStreamWithPossibleFlush(payload1);

        // Verify that the byte array was written exactly once.
        assertEquals("write should be called once for payload1", 1, recordingOut.getWriteCalls());
        // Verify that flush was called exactly once.
        assertEquals("flush should be called once for payload1", 1, recordingOut.getFlushCalls());

        // Reset counters for the next scenario.
        recordingOut.writeCalls = 0;
        recordingOut.flushCalls = 0;

        // --------------------------------------------------------------------
        // Scenario 2: immediateFlush = false  →  flush() must NOT be invoked.
        // --------------------------------------------------------------------
        appender.setImmediateFlush(false);
        byte[] payload2 = "second".getBytes(StandardCharsets.UTF_8);
        appender.writeByteArrayToOutputStreamWithPossibleFlush(payload2);

        // Verify that the byte array was written exactly once.
        assertEquals("write should be called once for payload2", 1, recordingOut.getWriteCalls());
        // Verify that flush was never called.
        assertEquals("flush should not be called for payload2", 0, recordingOut.getFlushCalls());

        // Additionally, ensure that the data actually made it into the underlying stream.
        // (Both payloads should be concatenated because we never reset the stream.)
        byte[] expected = new byte[payload1.length + payload2.length];
        System.arraycopy(payload1, 0, expected, 0, payload1.length);
        System.arraycopy(payload2, 0, expected, payload1.length, payload2.length);
        assertArrayEquals("underlying stream should contain both payloads", expected, realOut.toByteArray());
    }
}
