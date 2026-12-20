package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Comprehensive JUnit‑4 test suite for {@link OutputStreamAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API contract (getters / setters)</li>
 *   <li>Normal lifecycle (start → doAppend → stop)</li>
 *   <li>Header / footer handling via the encoder</li>
 *   <li>Immediate flush behaviour</li>
 *   <li>Layout‑to‑encoder conversion via {@code setLayout}</li>
 *   <li>Edge cases such as null encoder, null output stream, empty byte arrays</li>
 *   <li>Exception handling during write, header/footer creation and closing</li>
 *   <li>DeferredProcessingAware events</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete helper classes are defined
 * inside the test file to simulate the required behaviours.
 */
public class OutputStreamAppenderTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementations                                                */
    /* --------------------------------------------------------------------- */

    /**
     * Simple {@link Encoder} that returns configurable header/footer/encoded
     * bytes and can be instructed to throw an {@link IOException}.
     */
    private static class SimpleStringEncoder implements Encoder<String> {
        private byte[] header = new byte[0];
        private byte[] footer = new byte[0];
        private boolean failOnHeader;
        private boolean failOnFooter;
        private boolean failOnEncode;

        void setHeader(String h) {
            this.header = h != null ? h.getBytes(StandardCharsets.UTF_8) : new byte[0];
        }

        void setFooter(String f) {
            this.footer = f != null ? f.getBytes(StandardCharsets.UTF_8) : new byte[0];
        }

        void setFailOnHeader(boolean b) { this.failOnHeader = b; }
        void setFailOnFooter(boolean b) { this.failOnFooter = b; }
        void setFailOnEncode(boolean b) { this.failOnEncode = b; }

        @Override public byte[] headerBytes() {
            if (failOnHeader) {
                throw new RuntimeException(new IOException("header failure"));
            }
            return header;
        }

        @Override public byte[] footerBytes() {
            if (failOnFooter) {
                throw new RuntimeException(new IOException("footer failure"));
            }
            return footer;
        }

        @Override public byte[] encode(String event) {
            if (failOnEncode) {
                throw new RuntimeException(new IOException("encode failure"));
            }
            return event != null ? event.getBytes(StandardCharsets.UTF_8) : new byte[0];
        }

        // ContextAware & LifeCycle methods are no‑ops for the test
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /**
     * OutputStream that records written bytes and can be configured to throw
     * {@link IOException} on write, flush or close.
     */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private boolean failOnWrite = false;
        private boolean failOnFlush = false;
        private boolean failOnClose = false;
        private boolean flushed = false;
        private boolean closed = false;

        void setFailOnWrite(boolean b) { this.failOnWrite = b; }
        void setFailOnFlush(boolean b) { this.failOnFlush = b; }
        void setFailOnClose(boolean b) { this.failOnClose = b; }

        boolean isFlushed() { return flushed; }
        boolean isClosed() { return closed; }
        byte[] getBytes() { return baos.toByteArray(); }

        @Override public void write(int b) throws IOException {
            if (failOnWrite) {
                throw new IOException("write failure");
            }
            baos.write(b);
        }

        @Override public void flush() throws IOException {
            if (failOnFlush) {
                throw new IOException("flush failure");
            }
            flushed = true;
        }

        @Override public void close() throws IOException {
            if (failOnClose) {
                throw new IOException("close failure");
            }
            closed = true;
        }
    }

    /**
     * Simple event that implements {@link DeferredProcessingAware} so we can
     * verify that {@code prepareForDeferredProcessing()} is invoked.
     */
    private static class DeferredEvent implements DeferredProcessingAware {
        private boolean prepared = false;
        private final String payload;

        DeferredEvent(String payload) { this.payload = payload; }

        @Override public void prepareForDeferredProcessing() {
            prepared = true;
        }

        boolean isPrepared() { return prepared; }

        @Override public String toString() { return payload; }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public getters / setters                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetOutputStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        assertSame(ros, appender.getOutputStream());
    }

    @Test
    public void testGetSetEncoder() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        appender.setEncoder(enc);
        assertSame(enc, appender.getEncoder());
    }

    @Test
    public void testImmediateFlushFlag() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        assertTrue(appender.isImmediateFlush()); // default true
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush());
    }

    @Test
    public void testSetLayoutCreatesLayoutWrappingEncoder() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        Layout<String> layout = new Layout<String>() {
            @Override public String doLayout(String event) { return event; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };
        appender.setLayout(layout);
        assertTrue(appender.getEncoder() instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) appender.getEncoder();
        assertSame(layout, lwe.getLayout());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Lifecycle – start / stop                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartSucceedsWhenEncoderAndOutputStreamSet() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        enc.setHeader("HDR");
        enc.setFooter("FTR");
        appender.setEncoder(enc);
        appender.setOutputStream(new RecordingOutputStream());

        appender.start();
        assertTrue(appender.isStarted());

        // Header bytes should have been written
        RecordingOutputStream ros = (RecordingOutputStream) appender.getOutputStream();
        assertArrayEquals("HDR".getBytes(StandardCharsets.UTF_8), ros.getBytes());
    }

    @Test
    public void testStartFailsWhenEncoderMissing() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setOutputStream(new RecordingOutputStream());
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartFailsWhenOutputStreamMissing() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setEncoder(new SimpleStringEncoder());
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStopClosesStreamAndWritesFooter() throws IOException {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        enc.setHeader("HDR");
        enc.setFooter("FTR");
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setEncoder(enc);
        appender.setOutputStream(ros);
        appender.start();
        // clear header bytes written during start
        ros = (RecordingOutputStream) appender.getOutputStream(); // same instance
        ros.baos.reset();

        appender.stop();
        assertFalse(appender.isStarted());
        assertTrue(ros.isClosed());
        assertArrayEquals("FTR".getBytes(StandardCharsets.UTF_8), ros.getBytes());
    }

    @Test
    public void testStopWhenNotStartedDoesNothing() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        // no start
        appender.stop(); // should not throw
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 3. Append / writeOut                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDoAppendWritesEncodedBytes() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        enc.setHeader("");
        enc.setFooter("");
        appender.setEncoder(enc);
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.start();

        appender.doAppend("hello");
        assertArrayEquals("hello".getBytes(StandardCharsets.UTF_8), ros.getBytes());
    }

    @Test
    public void testDoAppendWithDeferredProcessingAware() {
        OutputStreamAppender<DeferredEvent> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        enc.setHeader("");
        enc.setFooter("");
        appender.setEncoder(enc);
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.start();

        DeferredEvent ev = new DeferredEvent("msg");
        appender.doAppend(ev);
        assertTrue(ev.isPrepared());
        assertArrayEquals("msg".getBytes(StandardCharsets.UTF_8), ros.getBytes());
    }

    @Test
    public void testDoAppendWhenEncoderEncodeReturnsNull() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder() {
            @Override public byte[] encode(String event) { return null; }
        };
        appender.setEncoder(enc);
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.start();

        appender.doAppend("anything");
        // nothing should be written (no NPE)
        assertEquals(0, ros.getBytes().length);
    }

    @Test
    public void testDoAppendWhenWriteFailsAppenderStops() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        RecordingOutputStream ros = new RecordingOutputStream();
        ros.setFailOnWrite(true);
        appender.setEncoder(enc);
        appender.setOutputStream(ros);
        appender.start();

        appender.doAppend("boom");
        assertFalse(appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 4. Immediate flush behaviour                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testImmediateFlushEnabledFlushesStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setEncoder(enc);
        appender.setOutputStream(ros);
        appender.setImmediateFlush(true);
        appender.start();

        appender.doAppend("data");
        assertTrue(ros.isFlushed());
    }

    @Test
    public void testImmediateFlushDisabledDoesNotFlush() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setEncoder(enc);
        appender.setOutputStream(ros);
        appender.setImmediateFlush(false);
        appender.start();

        appender.doAppend("data");
        assertFalse(ros.isFlushed());
    }

    /* --------------------------------------------------------------------- */
    /* 5. Encoder header / footer error handling                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHeaderIOExceptionCausesAppenderToNotStart() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        enc.setFailOnHeader(true);
        appender.setEncoder(enc);
        appender.setOutputStream(new RecordingOutputStream());

        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testFooterIOExceptionDuringStopLeavesAppenderStopped() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        enc.setFooter("FTR");
        enc.setFailOnFooter(true);
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setEncoder(enc);
        appender.setOutputStream(ros);
        appender.start();

        // stop should catch the exception but the appender is already stopped
        appender.stop();
        assertFalse(appender.isStarted());
        // stream should still be closed despite footer failure
        assertTrue(ros.isClosed());
    }

    /* --------------------------------------------------------------------- */
    /* 6. setOutputStream re‑initialises encoder when appender already started */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetOutputStreamWhileStartedWritesHeaderAgain() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        enc.setHeader("HDR1");
        RecordingOutputStream ros1 = new RecordingOutputStream();
        RecordingOutputStream ros2 = new RecordingOutputStream();

        appender.setEncoder(enc);
        appender.setOutputStream(ros1);
        appender.start(); // writes HDR1 to ros1
        assertArrayEquals("HDR1".getBytes(StandardCharsets.UTF_8), ros1.getBytes());

        // change header and set a new output stream while started
        enc.setHeader("HDR2");
        appender.setOutputStream(ros2); // should write HDR2 to ros2
        assertArrayEquals("HDR2".getBytes(StandardCharsets.UTF_8), ros2.getBytes());
        // old stream should have been closed
        assertTrue(ros1.isClosed());
    }

    /* --------------------------------------------------------------------- */
    /* 7. Edge case: null or empty header/footer / encoded data                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNullAndEmptyHeaderFooterAreIgnored() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder();
        enc.setHeader(null); // null header
        enc.setFooter("");   // empty footer
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setEncoder(enc);
        appender.setOutputStream(ros);
        appender.start(); // should not throw and not write anything
        assertEquals(0, ros.getBytes().length);
    }

    @Test
    public void testEmptyEncodedBytesAreIgnored() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder() {
            @Override public byte[] encode(String event) { return new byte[0]; }
        };
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setEncoder(enc);
        appender.setOutputStream(ros);
        appender.start();

        appender.doAppend("any");
        // nothing written
        assertEquals(0, ros.getBytes().length);
    }
}
