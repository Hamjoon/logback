package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests the protected method
 * {@link OutputStreamAppender#writeByteArrayToOutputStreamWithPossibleFlush(byte[])}.
 */
public class OutputStreamAppender_writeByteArrayToOutputStreamWithPossibleFlush_11_STest {

    /**
     * A tiny {@link OutputStream} that records whether {@code flush()} was invoked.
     */
    private static class RecordingOutputStream extends ByteArrayOutputStream {
        private boolean flushed = false;

        @Override
        public void flush() throws IOException {
            flushed = true;
            super.flush();
        }

        public boolean isFlushed() {
            return flushed;
        }

        public void resetFlushed() {
            flushed = false;
        }
    }

    /**
     * Subclass that makes the protected method accessible for testing and allows us
     * to inject a custom {@link OutputStream}.
     */
    private static class TestableOutputStreamAppender extends OutputStreamAppender<DeferredProcessingAware> {
        TestableOutputStreamAppender(OutputStream os) {
            // Use the public setter to inject the custom output stream.
            setOutputStream(os);
        }

        /** expose the protected method */
        void invokeWrite(byte[] bytes) throws IOException {
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    @Test
    public void testWriteByteArrayToOutputStreamWithPossibleFlush() throws Exception {
        // Prepare a recording output stream and the appender under test
        RecordingOutputStream ros = new RecordingOutputStream();
        TestableOutputStreamAppender appender = new TestableOutputStreamAppender(ros);

        // ---- Scenario 1: immediateFlush = true ----
        appender.setImmediateFlush(true);
        byte[] data1 = "hello".getBytes("UTF-8");
        appender.invokeWrite(data1);

        // Verify that the bytes were written correctly
        assertArrayEquals("Output stream should contain the written bytes",
                data1, ros.toByteArray());

        // Verify that flush was performed
        assertTrue("Flush should have been called when immediateFlush is true", ros.isFlushed());

        // Reset for next scenario
        ros.reset();
        ros.resetFlushed();

        // ---- Scenario 2: immediateFlush = false ----
        appender.setImmediateFlush(false);
        byte[] data2 = "world".getBytes("UTF-8");
        appender.invokeWrite(data2);

        // Verify that the bytes were written correctly
        assertArrayEquals("Output stream should contain the written bytes",
                data2, ros.toByteArray());

        // Verify that flush was NOT performed
        assertFalse("Flush should NOT have been called when immediateFlush is false", ros.isFlushed());
    }
}
