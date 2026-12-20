package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Test suite for {@link OutputStreamAppender}.
 *
 * Public methods of {@code OutputStreamAppender} (generated for reference):
 *
 * <pre>
 * public OutputStream getOutputStream()
 * public void start()
 * public void setLayout(Layout<E> layout)
 * public void stop()
 * public void setOutputStream(OutputStream outputStream)
 * public Encoder<E> getEncoder()
 * public void setEncoder(Encoder<E> encoder)
 * public boolean isImmediateFlush()
 * public void setImmediateFlush(boolean immediateFlush)
 * </pre>
 *
 * The tests below cover normal behaviour, edge‑cases and exception handling.
 */
public class OutputStreamAppenderTest {

    /**
     * Simple {@link Encoder} implementation that can be configured to
     * throw {@link IOException} on specific method calls.
     */
    private static class SimpleEncoder implements Encoder<String> {
        private boolean failHeader;
        private boolean failFooter;
        private boolean failEncode;
        private final byte[] header = "HEADER".getBytes();
        private final byte[] footer = "FOOTER".getBytes();

        SimpleEncoder() {}

        SimpleEncoder failHeader() { this.failHeader = true; return this; }
        SimpleEncoder failFooter() { this.failFooter = true; return this; }
        SimpleEncoder failEncode() { this.failEncode = true; return this; }

        @Override public byte[] headerBytes() {
            if (failHeader) throw new RuntimeException(new IOException("header I/O error"));
            return header;
        }

        @Override public byte[] encode(String event) {
            if (failEncode) throw new RuntimeException(new IOException("encode I/O error"));
            return ("EVENT:" + event).getBytes();
        }

        @Override public byte[] footerBytes() {
            if (failFooter) throw new RuntimeException(new IOException("footer I/O error"));
            return footer;
        }

        // the remaining ContextAware & LifeCycle methods are no‑ops for the test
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
     * Simple {@link Layout} implementation – used only to verify that
     * {@code setLayout(..)} creates a {@link LayoutWrappingEncoder}.
     */
    private static class SimpleLayout implements Layout<String> {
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
    }

    /**
     * Event that implements {@link DeferredProcessingAware} so that we can
     * verify that {@code subAppend(..)} invokes {@code prepareForDeferredProcessing()}.
     */
    private static class DeferredEvent implements DeferredProcessingAware {
        boolean prepared = false;
        @Override public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    /**
     * OutputStream that records whether {@code flush()} was called and can be
     * forced to throw {@link IOException} on {@code write(byte[])}.
     */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean flushed = false;
        private boolean failWrite = false;

        RecordingOutputStream failWrite() { this.failWrite = true; return this; }

        boolean wasFlushed() { return flushed; }
        byte[] getData() { return delegate.toByteArray(); }

        @Override public void write(int b) throws IOException {
            if (failWrite) throw new IOException("forced write error");
            delegate.write(b);
        }

        @Override public void write(byte[] b) throws IOException {
            if (failWrite) throw new IOException("forced write error");
            delegate.write(b);
        }

        @Override public void flush() {
            flushed = true;
        }

        @Override public void close() throws IOException {
            delegate.close();
        }
    }

    /* --------------------------------------------------------------
     * Basic getter / setter tests
     * -------------------------------------------------------------- */

    @Test
    public void testGetOutputStreamInitiallyNull() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        assertNull("outputStream should be null before configuration", appender.getOutputStream());
    }

    @Test
    public void testSetOutputStreamClosesPrevious() throws IOException {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream first = new RecordingOutputStream();
        appender.setOutputStream(first);
        assertSame(first, appender.getOutputStream());

        // set a second stream – the first one must be closed
        RecordingOutputStream second = new RecordingOutputStream();
        appender.setOutputStream(second);
        // after closing, the first stream's internal ByteArrayOutputStream should be closed,
        // which we can verify by attempting to write to it and expecting an IOException.
        try {
            first.write('x');
            fail("Expected IOException because the first stream should have been closed");
        } catch (IOException expected) {
            // ok
        }
        assertSame(second, appender.getOutputStream());
    }

    /* --------------------------------------------------------------
     * start() tests – normal and error paths
     * -------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenEncoderOrStreamMissing() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.start();
        assertFalse("Appender should not be started when encoder and outputStream are missing", appender.isStarted());
    }

    @Test
    public void testStartSucceedsWithEncoderAndStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setEncoder(new SimpleEncoder());
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.start();
        assertTrue("Appender should be started when encoder and outputStream are set", appender.isStarted());
    }

    /* --------------------------------------------------------------
     * setLayout() test – creates a LayoutWrappingEncoder
     * -------------------------------------------------------------- */

    @Test
    public void testSetLayoutCreatesLayoutWrappingEncoder() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        Encoder<String> enc = appender.getEncoder();
        assertNotNull("Encoder should be created by setLayout", enc);
        assertTrue("Encoder should be an instance of LayoutWrappingEncoder",
                enc instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) enc;
        assertSame("The wrapped layout should be the one supplied", layout, lwe.getLayout());
    }

    /* --------------------------------------------------------------
     * writeBytes edge‑cases (null / empty arrays)
     * -------------------------------------------------------------- */

    @Test
    public void testWriteBytesIgnoresNullOrEmptyArray() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.setEncoder(new SimpleEncoder()); // encoder needed for internal checks
        appender.start();

        // Use reflection to invoke the private writeBytes method
        java.lang.reflect.Method m = OutputStreamAppender.class.getDeclaredMethod("writeBytes", byte[].class);
        m.setAccessible(true);
        // null array
        m.invoke(appender, (Object) null);
        // empty array
        m.invoke(appender, new byte[0]);

        assertEquals("No data should have been written for null/empty byte arrays", 0, out.getData().length);
    }

    /* --------------------------------------------------------------
     * encoderInit() – header handling
     * -------------------------------------------------------------- */

    @Test
    public void testEncoderInitWritesHeader() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        SimpleEncoder enc = new SimpleEncoder();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.start(); // start triggers encoderInit

        assertArrayEquals("Header bytes must be written during start()", "HEADER".getBytes(), out.getData());
    }

    @Test
    public void testEncoderInitIOExceptionStopsAppender() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        SimpleEncoder enc = new SimpleEncoder().failHeader();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.start();

        assertFalse("Appender should not be started when encoder header throws IOException", appender.isStarted());
    }

    /* --------------------------------------------------------------
     * encoderClose() – footer handling (indirectly via stop())
     * -------------------------------------------------------------- */

    @Test
    public void testEncoderCloseWritesFooterOnStop() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        SimpleEncoder enc = new SimpleEncoder();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.start();

        // Clear any data written by header
        out.flush();
        out = new RecordingOutputStream(); // replace to capture only footer
        appender.setOutputStream(out); // set new stream, previous one closed

        // invoke stop() which calls encoderClose()
        appender.stop();

        assertArrayEquals("Footer bytes must be written during stop()", "FOOTER".getBytes(), out.getData());
    }

    @Test
    public void testEncoderCloseIOExceptionStopsAppender() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        SimpleEncoder enc = new SimpleEncoder().failFooter();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.start();

        // stop should attempt to write footer and then mark appender as not started
        appender.stop();
        assertFalse("Appender should be stopped after footer IOException", appender.isStarted());
    }

    /* --------------------------------------------------------------
     * Immediate flush behaviour
     * -------------------------------------------------------------- */

    @Test
    public void testImmediateFlushTrueFlushesStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        SimpleEncoder enc = new SimpleEncoder();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.setImmediateFlush(true);
        appender.start();

        appender.doAppend("msg");
        assertTrue("Stream should have been flushed when immediateFlush is true", out.wasFlushed());
    }

    @Test
    public void testImmediateFlushFalseDoesNotFlushStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        SimpleEncoder enc = new SimpleEncoder();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.setImmediateFlush(false);
        appender.start();

        appender.doAppend("msg");
        assertFalse("Stream should NOT be flushed when immediateFlush is false", out.wasFlushed());
    }

    /* --------------------------------------------------------------
     * subAppend() – DeferredProcessingAware handling
     * -------------------------------------------------------------- */

    @Test
    public void testSubAppendInvokesPrepareForDeferredProcessing() {
        OutputStreamAppender<DeferredEvent> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        SimpleEncoder enc = new SimpleEncoder();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.start();

        DeferredEvent event = new DeferredEvent();
        appender.doAppend(event);
        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing() must be called", event.prepared);
    }

    /* --------------------------------------------------------------
     * IOException during writeOut – appender should stop and add status
     * -------------------------------------------------------------- */

    @Test
    public void testIOExceptionDuringWriteOutStopsAppender() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream().failWrite(); // force IOException on write
        SimpleEncoder enc = new SimpleEncoder();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.start();

        // The write will throw; after the call the appender must be stopped
        appender.doAppend("msg");
        assertFalse("Appender should be stopped after IOException during write", appender.isStarted());
    }

    /* --------------------------------------------------------------
     * stop() – ensures underlying stream is closed
     * -------------------------------------------------------------- */

    @Test
    public void testStopClosesUnderlyingStream() throws IOException {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        SimpleEncoder enc = new SimpleEncoder();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.start();

        appender.stop();

        // After stop the stream is closed; any further write should raise IOException
        try {
            out.write('x');
            fail("Expected IOException because stream should be closed after stop()");
        } catch (IOException expected) {
            // ok
        }
    }

    /* --------------------------------------------------------------
     * Helper – reflectively invoke protected writeOut for direct exception test
     * -------------------------------------------------------------- */

    @Test
    public void testWriteOutUsesEncoderAndWritesBytes() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        SimpleEncoder enc = new SimpleEncoder();
        appender.setOutputStream(out);
        appender.setEncoder(enc);
        appender.start();

        java.lang.reflect.Method writeOut = OutputStreamAppender.class.getDeclaredMethod("writeOut", Object.class);
        writeOut.setAccessible(true);
        writeOut.invoke(appender, "data");

        assertArrayEquals("Encoded data must be written to the stream",
                ("EVENT:data").getBytes(), out.getData());
    }

    /* --------------------------------------------------------------
     * Verify that getEncoder()/setEncoder() work as simple bean accessors
     * -------------------------------------------------------------- */

    @Test
    public void testEncoderGetterSetter() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleEncoder enc = new SimpleEncoder();
        appender.setEncoder(enc);
        assertSame("Getter should return the encoder set via setter", enc, appender.getEncoder());
    }

    @Test
    public void testImmediateFlushGetterSetter() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush());
        appender.setImmediateFlush(true);
        assertTrue(appender.isImmediateFlush());
    }

    /* --------------------------------------------------------------
     * Verify that getOutputStream() returns the stream set via setOutputStream()
     * -------------------------------------------------------------- */

    @Test
    public void testGetOutputStreamAfterSetting() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        assertSame("getOutputStream should return the stream provided via setOutputStream", out,
                appender.getOutputStream());
    }
}
