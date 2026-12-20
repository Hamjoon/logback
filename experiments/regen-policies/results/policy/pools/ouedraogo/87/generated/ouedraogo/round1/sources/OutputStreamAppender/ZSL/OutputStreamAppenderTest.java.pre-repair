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
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class OutputStreamAppenderTest {

    /* --------------------------------------------------------------
     * Simple concrete Encoder implementation used by the tests.
     * ------------------------------------------------------------ */
    private static class SimpleStringEncoder implements Encoder<String> {
        private final byte[] header;
        private final byte[] footer;
        private final boolean failHeader;
        private final boolean failFooter;

        SimpleStringEncoder(String header, String footer) {
            this(header, footer, false, false);
        }

        SimpleStringEncoder(String header, String footer, boolean failHeader, boolean failFooter) {
            this.header = header != null ? header.getBytes(StandardCharsets.UTF_8) : new byte[0];
            this.footer = footer != null ? footer.getBytes(StandardCharsets.UTF_8) : new byte[0];
            this.failHeader = failHeader;
            this.failFooter = failFooter;
        }

        @Override
        public byte[] headerBytes() {
            if (failHeader) {
                throw new RuntimeException("header failure");
            }
            return header;
        }

        @Override
        public byte[] encode(String event) {
            return event != null ? event.getBytes(StandardCharsets.UTF_8) : new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            if (failFooter) {
                throw new RuntimeException("footer failure");
            }
            return footer;
        }

        // ----- ContextAware & LifeCycle stubs (no‑op) -----------------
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

    /* --------------------------------------------------------------
     * Simple Layout implementation used to test setLayout().
     * ------------------------------------------------------------ */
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

    /* --------------------------------------------------------------
     * Simple DeferredProcessingAware event.
     * ------------------------------------------------------------ */
    private static class DeferredString implements DeferredProcessingAware {
        private final String value;
        private boolean prepared = false;

        DeferredString(String v) { this.value = v; }

        @Override public void prepareForDeferredProcessing() { prepared = true; }

        @Override public String toString() { return value; }

        boolean isPrepared() { return prepared; }
    }

    /* --------------------------------------------------------------
     * OutputStream that records flush/close calls.
     * ------------------------------------------------------------ */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private final AtomicBoolean flushed = new AtomicBoolean(false);
        private final AtomicBoolean closed = new AtomicBoolean(false);

        @Override public void write(int b) throws IOException { delegate.write(b); }

        @Override public void write(byte[] b) throws IOException { delegate.write(b); }

        @Override public void write(byte[] b, int off, int len) throws IOException { delegate.write(b, off, len); }

        @Override public void flush() throws IOException {
            flushed.set(true);
            super.flush();
        }

        @Override public void close() throws IOException {
            closed.set(true);
            super.close();
        }

        byte[] toByteArray() { return delegate.toByteArray(); }

        boolean isFlushed() { return flushed.get(); }

        boolean isClosed() { return closed.get(); }
    }

    /* --------------------------------------------------------------
     * 1. start() without required components → appender not started.
     * ------------------------------------------------------------ */
    @Test
    public void testStartWithoutEncoderOrStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setName("test");
        // deliberately do NOT set encoder nor output stream
        appender.start();
        assertFalse("Appender should not be started when encoder and stream are missing", appender.isStarted());
    }

    /* --------------------------------------------------------------
     * 2. Proper start with encoder and output stream.
     * ------------------------------------------------------------ */
    @Test
    public void testProperStartWritesHeader() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder("HDR", "FTR");
        appender.setEncoder(enc);
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.setName("test2");
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // Header should have been written
        assertArrayEquals("Header bytes must be present", "HDR".getBytes(StandardCharsets.UTF_8), out.toByteArray());
        assertTrue("Flush should be performed because immediateFlush defaults to true", out.isFlushed());
    }

    /* --------------------------------------------------------------
     * 3. subAppend writes encoded event and footer on stop().
     * ------------------------------------------------------------ */
    @Test
    public void testAppendAndStopWritesEventAndFooter() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder("H", "F");
        appender.setEncoder(enc);
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.setName("test3");
        appender.start();

        // Append an event
        appender.doAppend("MESSAGE");
        // Expected bytes: header + encoded event
        byte[] expectedAfterAppend = "HMESSAGE".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expectedAfterAppend, out.toByteArray());

        // Stop should write footer and close stream
        appender.stop();
        byte[] expectedFinal = "HMESSAGEF".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Footer must be appended on stop", expectedFinal, out.toByteArray());
        assertTrue("OutputStream must be closed after stop", out.isClosed());
    }

    /* --------------------------------------------------------------
     * 4. immediateFlush flag controls flushing.
     * ------------------------------------------------------------ */
    @Test
    public void testImmediateFlushFlag() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder("H", "F");
        appender.setEncoder(enc);
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.setImmediateFlush(false);
        appender.setName("test4");
        appender.start();

        // Append an event – flush should NOT happen
        appender.doAppend("E");
        assertFalse("Flush must not occur when immediateFlush is false", out.isFlushed());

        // Manually flush to verify stream is still usable
        try {
            out.flush();
        } catch (IOException ignored) {}
        assertTrue("Manual flush works", out.isFlushed());
    }

    /* --------------------------------------------------------------
     * 5. setLayout creates a LayoutWrappingEncoder.
     * ------------------------------------------------------------ */
    @Test
    public void testSetLayoutCreatesLayoutWrappingEncoder() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        assertNotNull("Encoder must be set after setLayout", appender.getEncoder());
        assertTrue("Encoder must be a LayoutWrappingEncoder",
                appender.getEncoder() instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<?> lwe = (LayoutWrappingEncoder<?>) appender.getEncoder();
        assertSame("Layout should be wrapped inside the encoder", layout, lwe.getLayout());
    }

    /* --------------------------------------------------------------
     * 6. Encoder header exception → appender not started.
     * ------------------------------------------------------------ */
    @Test
    public void testEncoderHeaderExceptionStopsStart() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder badEnc = new SimpleStringEncoder("H", "F", true, false); // failHeader = true
        appender.setEncoder(badEnc);
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.setName("test6");
        appender.start();

        assertFalse("Appender must not be started when encoder header throws", appender.isStarted());
    }

    /* --------------------------------------------------------------
     * 7. Encoder footer exception during stop → started flag cleared.
     * ------------------------------------------------------------ */
    @Test
    public void testEncoderFooterExceptionClearsStartedFlag() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder badEnc = new SimpleStringEncoder("H", "F", false, true); // failFooter = true
        appender.setEncoder(badEnc);
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.setName("test7");
        appender.start();
        assertTrue("Appender should be started before stop", appender.isStarted());

        appender.stop(); // footer write will fail
        assertFalse("Appender must be marked not started after footer failure", appender.isStarted());
    }

    /* --------------------------------------------------------------
     * 8. setOutputStream closes previously set stream.
     * ------------------------------------------------------------ */
    @Test
    public void testSetOutputStreamClosesPreviousStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        RecordingOutputStream first = new RecordingOutputStream();
        appender.setOutputStream(first);
        // now set a second stream; first should be closed
        RecordingOutputStream second = new RecordingOutputStream();
        appender.setOutputStream(second);
        assertTrue("First stream must be closed when replaced", first.isClosed());
        assertFalse("Second stream should not be closed yet", second.isClosed());
    }

    /* --------------------------------------------------------------
     * 9. DeferredProcessingAware event triggers prepareForDeferredProcessing().
     * ------------------------------------------------------------ */
    @Test
    public void testDeferredProcessingAwareIsPrepared() {
        OutputStreamAppender<DeferredString> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder("H", "F");
        appender.setEncoder(enc);
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.setName("test9");
        appender.start();

        DeferredString event = new DeferredString("DEFERRED");
        appender.doAppend(event);
        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing must be called", event.isPrepared());
    }

    /* --------------------------------------------------------------
     * 10. writeBytes ignores null or empty byte arrays.
     * ------------------------------------------------------------ */
    @Test
    public void testWriteBytesIgnoresNullOrEmpty() throws Exception {
        // Use a subclass to expose the protected writeBytes method via reflection
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder(null, null);
        appender.setEncoder(enc);
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.setName("test10");
        appender.start();

        // Access private method via reflection
        java.lang.reflect.Method writeBytes = OutputStreamAppender.class.getDeclaredMethod("writeBytes", byte[].class);
        writeBytes.setAccessible(true);
        writeBytes.invoke(appender, (Object) null);
        writeBytes.invoke(appender, new byte[0]);

        // No data should have been written and stream should stay untouched
        assertEquals(0, out.toByteArray().length);
    }
}
