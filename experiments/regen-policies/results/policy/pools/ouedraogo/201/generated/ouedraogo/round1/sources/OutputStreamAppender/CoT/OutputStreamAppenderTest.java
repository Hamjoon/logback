package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Public methods of {@link OutputStreamAppender} (generated for reference)
 *
 * <pre>
 * public OutputStream getOutputStream()
 * public void start()
 * public void setLayout(Layout&lt;E&gt; layout)
 * protected void append(E eventObject)
 * public void stop()
 * protected void closeOutputStream()
 * void encoderClose()
 * public void setOutputStream(OutputStream outputStream)
 * void encoderInit()
 * protected void writeOut(E event) throws IOException
 * private void writeBytes(byte[] byteArray) throws IOException
 * protected void updateByteCount(byte[] byteArray)
 * protected final void writeByteArrayToOutputStreamWithPossibleFlush(byte[] byteArray) throws IOException
 * protected void subAppend(E event)
 * public Encoder&lt;E&gt; getEncoder()
 * public void setEncoder(Encoder&lt;E&gt; encoder)
 * public boolean isImmediateFlush()
 * public void setImmediateFlush(boolean immediateFlush)
 * </pre>
 */
public class OutputStreamAppenderTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Very small {@link Layout} implementation used for the tests.
     */
    static class SimpleLayout implements Layout<String> {

        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return "HEADER"; }
        @Override public String getPresentationHeader() { return ""; }
        @Override public String getPresentationFooter() { return ""; }
        @Override public String getFileFooter() { return "FOOTER"; }
        @Override public String getContentType() { return "text/plain"; }

        // ContextAware & LifeCycle contract – no‑op for the test
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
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
     * Simple {@link Encoder} implementation that can be configured to
     * return a specific byte array, a header, a footer and optionally throw
     * an {@link IOException} from {@code encode}.
     */
    static class SimpleEncoder implements Encoder<String> {

        private final byte[] header;
        private final byte[] footer;
        private final byte[] payload;
        private boolean started = false;
        private boolean failOnEncode = false;

        SimpleEncoder(String header, String footer, String payload) {
            this.header = header != null ? header.getBytes(StandardCharsets.UTF_8) : new byte[0];
            this.footer = footer != null ? footer.getBytes(StandardCharsets.UTF_8) : new byte[0];
            this.payload = payload != null ? payload.getBytes(StandardCharsets.UTF_8) : null;
        }

        void setFailOnEncode(boolean fail) {
            this.failOnEncode = fail;
        }

        @Override public byte[] headerBytes() { return header; }
        @Override public byte[] footerBytes() { return footer; }

        @Override
        public byte[] encode(String event) {
            if (failOnEncode) {
                // Simulate an encoding failure that later results in an IOException
                // when the appender tries to write the returned bytes.
                return null; // returning null will be ignored by writeBytes – we instead trigger via payload
            }
            return payload;
        }

        // LifeCycle & ContextAware contract – no‑op for the test
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /**
     * {@link OutputStream} that records what has been written and how many times
     * {@code flush()} has been called.  It can be configured to throw an
     * {@link IOException} on write().
     */
    static class RecordingOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private int flushCount = 0;
        private boolean failOnWrite = false;

        void setFailOnWrite(boolean fail) { this.failOnWrite = fail; }

        int getFlushCount() { return flushCount; }

        byte[] getWrittenBytes() { return delegate.toByteArray(); }

        @Override public void write(int b) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced write failure");
            }
            delegate.write(b);
        }

        @Override public void write(byte[] b, int off, int len) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced write failure");
            }
            delegate.write(b, off, len);
        }

        @Override public void flush() {
            flushCount++;
        }
    }

    /**
     * Simple event that implements {@link DeferredProcessingAware} so that
     * the {@code subAppend} path exercising {@code prepareForDeferredProcessing}
     * can be verified.
     */
    static class SimpleEvent implements DeferredProcessingAware {
        boolean prepared = false;
        final String message;

        SimpleEvent(String message) { this.message = message; }

        @Override public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    /** 1. start() without encoder or output stream must leave appender stopped. */
    @Test
    public void testStartWithoutEncoderOrOutputStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.start();
        assertFalse("Appender should not be started when encoder and outputStream are missing",
                appender.isStarted());
    }

    /** 2. start() with proper encoder and output stream should start the appender and write the header. */
    @Test
    public void testStartWithEncoderAndOutputStreamWritesHeader() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        // encoder based on LayoutWrappingEncoder + SimpleLayout
        LayoutWrappingEncoder<String> lwe = new LayoutWrappingEncoder<>();
        lwe.setLayout(new SimpleLayout());
        lwe.start(); // start the encoder so that headerBytes() works
        appender.setEncoder(lwe);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // header from SimpleLayout is "HEADER"
        String written = baos.toString(StandardCharsets.UTF_8.name());
        assertTrue("Header should be written on start", written.startsWith("HEADER"));
    }

    /** 3. setOutputStream() after the appender has started should re‑initialise the encoder (write header again). */
    @Test
    public void testSetOutputStreamAfterStartWritesHeaderAgain() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        LayoutWrappingEncoder<String> lwe = new LayoutWrappingEncoder<>();
        lwe.setLayout(new SimpleLayout());
        lwe.start();
        appender.setEncoder(lwe);
        appender.setOutputStream(new ByteArrayOutputStream());

        appender.start();
        assertTrue(appender.isStarted());

        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros); // re‑set while started

        // The new stream should contain the header
        String written = new String(ros.getWrittenBytes(), StandardCharsets.UTF_8);
        assertTrue("Header must be written to the newly set output stream", written.startsWith("HEADER"));
    }

    /** 4. When immediateFlush is true (default) the stream must be flushed for each write. */
    @Test
    public void testImmediateFlushTrueFlushesStream() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        // use simple encoder that returns a payload
        SimpleEncoder encoder = new SimpleEncoder(null, null, "payload");
        encoder.start();
        appender.setEncoder(encoder);

        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.start();

        // default immediateFlush == true
        appender.doAppend("any");

        assertEquals("flush() should have been called once", 1, ros.getFlushCount());
    }

    /** 5. When immediateFlush is false the stream must not be flushed after a write. */
    @Test
    public void testImmediateFlushFalseDoesNotFlush() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        SimpleEncoder encoder = new SimpleEncoder(null, null, "payload");
        encoder.start();
        appender.setEncoder(encoder);
        appender.setImmediateFlush(false);

        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.start();

        appender.doAppend("any");

        assertEquals("flush() should not be called when immediateFlush is false", 0, ros.getFlushCount());
    }

    /** 6. Encoder that returns null/empty payload must not write anything to the stream. */
    @Test
    public void testEncoderReturnsNullOrEmptyDoesNotWrite() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        // Encoder that returns null payload
        SimpleEncoder nullEncoder = new SimpleEncoder(null, null, null);
        nullEncoder.start();
        appender.setEncoder(nullEncoder);

        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.start();

        appender.doAppend("event");

        assertEquals("No bytes should have been written for null payload", 0, ros.getWrittenBytes().length);
    }

    /** 7. If the underlying OutputStream throws IOException, the appender must stop. */
    @Test
    public void testIOExceptionDuringWriteStopsAppender() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        SimpleEncoder encoder = new SimpleEncoder(null, null, "data");
        encoder.start();
        appender.setEncoder(encoder);

        RecordingOutputStream ros = new RecordingOutputStream();
        ros.setFailOnWrite(true); // force IOException on write
        appender.setOutputStream(ros);
        appender.start();

        // first append – should cause IOException and stop the appender
        appender.doAppend("event");
        assertFalse("Appender must be stopped after write failure", appender.isStarted());

        // subsequent appends must be ignored
        ros.setFailOnWrite(false);
        appender.doAppend("another");
        assertEquals("No data should be written after the appender has stopped", 0, ros.getWrittenBytes().length);
    }

    /** 8. subAppend should invoke DeferredProcessingAware.prepareForDeferredProcessing(). */
    @Test
    public void testDeferredProcessingAwareIsPrepared() throws Exception {
        OutputStreamAppender<SimpleEvent> appender = new OutputStreamAppender<>();

        SimpleEncoder encoder = new SimpleEncoder(null, null, "msg");
        encoder.start();
        appender.setEncoder(encoder);

        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.start();

        SimpleEvent event = new SimpleEvent("hello");
        appender.doAppend(event);

        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing() must be called", event.prepared);
    }

    /** 9. closeOutputStream() must write the footer before closing the stream. */
    @Test
    public void testCloseOutputStreamWritesFooter() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();

        SimpleEncoder encoder = new SimpleEncoder(null, "FOOTER", "body");
        encoder.start();
        appender.setEncoder(encoder);

        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.start();

        // write a body so that the stream is not empty
        appender.doAppend("ignored");

        // invoke stop() which calls closeOutputStream()
        appender.stop();

        String written = new String(ros.getWrittenBytes(), StandardCharsets.UTF_8);
        assertTrue("Footer must be present after closeOutputStream()", written.contains("FOOTER"));
    }

    /** 10. getEncoder() / setEncoder() simple getter/setter test. */
    @Test
    public void testGetSetEncoder() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleEncoder encoder = new SimpleEncoder(null, null, "x");
        appender.setEncoder(encoder);
        assertSame("Getter must return the encoder that was set", encoder, appender.getEncoder());
    }

    /** 11. getOutputStream() returns the stream that was set. */
    @Test
    public void testGetOutputStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        assertSame("getOutputStream should return the previously set stream", baos, appender.getOutputStream());
    }

    /** 12. setLayout() must replace the encoder with a LayoutWrappingEncoder and log warnings. */
    @Test
    public void testSetLayoutCreatesLayoutWrappingEncoder() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleLayout layout = new SimpleLayout();

        // No warnings are captured here, we only verify that encoder is an instance of LayoutWrappingEncoder
        appender.setLayout(layout);
        assertTrue("Encoder should be a LayoutWrappingEncoder after setLayout()",
                appender.getEncoder() instanceof LayoutWrappingEncoder);
    }

    /** 13. stop() when appender is not started must be a no‑op. */
    @Test
    public void testStopWhenNotStartedDoesNothing() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        // not started
        appender.stop(); // should not throw
        assertFalse(appender.isStarted());
    }
}
