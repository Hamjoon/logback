package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests the protected {@code subAppend(E)} method of {@link OutputStreamAppender}.
 */
public class OutputStreamAppender_subAppend_12_SDTest {

    /**
     * Verifies that {@code subAppend} delegates encoding to the configured {@link Encoder},
     * writes the encoded bytes to the configured {@link OutputStream} and flushes the stream
     * when {@code immediateFlush} is {@code true} (the default).
     */
    @Test
    public void testSubAppend() throws Exception {
        // --- arrange ---------------------------------------------------------
        // a simple encoder that writes a constant byte sequence
        class TestEncoder implements Encoder<String> {
            private OutputStream os;

            @Override
            public void doEncode(String event) throws IOException {
                // ignore the event, just write a known payload
                os.write("encoded".getBytes("UTF-8"));
            }

            @Override
            public void setOutputStream(OutputStream os) {
                this.os = os;
            }

            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public void close() throws IOException {
                // no‑op
            }

            @Override
            public byte[] headerBytes() {
                return new byte[0];
            }

            @Override
            public byte[] footerBytes() {
                return new byte[0];
            }
        }

        // an OutputStream that records whether flush() was invoked
        class TestOutputStream extends ByteArrayOutputStream {
            boolean flushCalled = false;

            @Override
            public void flush() throws IOException {
                super.flush();
                flushCalled = true;
            }
        }

        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        TestOutputStream testOut = new TestOutputStream();
        TestEncoder encoder = new TestEncoder();

        appender.setOutputStream(testOut);
        appender.setEncoder(encoder);
        appender.start();               // puts the appender into the started state

        // --- act -------------------------------------------------------------
        appender.subAppend("any event");

        // --- assert ----------------------------------------------------------
        // the encoder should have written the constant payload
        String written = testOut.toString("UTF-8");
        assertEquals("encoded", written);

        // the appender should have flushed the stream (default immediateFlush = true)
        assertTrue("OutputStream.flush() should have been called", testOut.flushCalled);
    }
}
