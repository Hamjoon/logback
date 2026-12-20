package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_SBDTest {

    /**
     * Helper appender that exposes the protected {@code writeByteArrayToOutputStreamWithPossibleFlush}
     * method and allows us to set the {@code outputStream} and {@code immediateFlush} fields.
     */
    private static class TestAppender extends OutputStreamAppender<Object> {
        void invokeWrite(byte[] bytes) throws IOException {
            // call the method under test
            super.writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }

        void setOutputStream(OutputStream os) {
            this.outputStream = os;
        }

        void setImmediateFlush(boolean flag) {
            this.immediateFlush = flag;
        }
    }

    /**
     * Simple {@link OutputStream} implementation that records written bytes and the number of
     * {@code flush()} invocations.
     */
    private static class RecordingOutputStream extends OutputStream {
        private final java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        private int flushCount = 0;

        @Override
        public void write(int b) {
            baos.write(b);
        }

        @Override
        public void write(byte[] b) {
            baos.write(b, 0, b.length);
        }

        @Override
        public void flush() {
            flushCount++;
        }

        byte[] getWrittenBytes() {
            return baos.toByteArray();
        }

        int getFlushCount() {
            return flushCount;
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        final byte[] payload = "logback-test".getBytes(StandardCharsets.UTF_8);

        // ---------- Scenario 1: immediateFlush = true ----------
        TestAppender appender = new TestAppender();
        RecordingOutputStream ros1 = new RecordingOutputStream();
        appender.setOutputStream(ros1);
        appender.setImmediateFlush(true);

        appender.invokeWrite(payload);

        assertArrayEquals("Bytes written should match payload when immediateFlush is true",
                payload, ros1.getWrittenBytes());
        assertEquals("Flush should be called exactly once when immediateFlush is true",
                1, ros1.getFlushCount());

        // ---------- Scenario 2: immediateFlush = false ----------
        RecordingOutputStream ros2 = new RecordingOutputStream();
        appender.setOutputStream(ros2);
        appender.setImmediateFlush(false);

        appender.invokeWrite(payload);

        assertArrayEquals("Bytes written should match payload when immediateFlush is false",
                payload, ros2.getWrittenBytes());
        assertEquals("Flush should not be called when immediateFlush is false",
                0, ros2.getFlushCount());
    }
}
