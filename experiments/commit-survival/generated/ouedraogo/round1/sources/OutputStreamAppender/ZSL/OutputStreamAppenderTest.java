package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link OutputStreamAppender}.
 *
 * The tests avoid any mocking frameworks and use only concrete implementations
 * that are built inside the test class.  All protected members that need to be
 * exercised are accessed through a small test‑specific subclass.
 */
public class OutputStreamAppenderTest {

    /**
     * Simple {@link Encoder} implementation for {@link String} events.
     * It records how many times each method is called and returns deterministic
     * byte arrays for header, footer and the encoded event.
     */
    private static class StringEncoder implements Encoder<String> {
        private Context context;
        private int headerCalls = 0;
        private int footerCalls = 0;
        private int encodeCalls = 0;
        private boolean started = false;

        @Override
        public byte[] headerBytes() {
            headerCalls++;
            return "HEADER".getBytes();
        }

        @Override
        public byte[] footerBytes() {
            footerCalls++;
            return "FOOTER".getBytes();
        }

        @Override
        public byte[] encode(String event) {
            encodeCalls++;
            return ("EVENT:" + event).getBytes();
        }

        // ----- LifeCycle & ContextAware implementation (no‑op) -----
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Simple {@link Layout} implementation – used only to verify that
     * {@link OutputStreamAppender#setLayout(Layout)} creates a
     * {@link LayoutWrappingEncoder} and stores the layout.
     */
    private static class DummyLayout implements Layout<String> {
        private Context context;
        @Override public String doLayout(String event) { return null; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Event that implements {@link DeferredProcessingAware} so we can verify
     * that {@code prepareForDeferredProcessing()} is invoked by {@code subAppend}.
     */
    private static class DeferredEvent implements DeferredProcessingAware {
        private boolean prepared = false;
        @Override public void prepareForDeferredProcessing() { prepared = true; }
        public boolean isPrepared() { return prepared; }
        @Override public String toString() { return "deferred-event"; }
    }

    /**
     * A tiny {@link OutputStream} that records written bytes, flushes and close
     * calls.  It is deliberately not a {@link java.io.ByteArrayOutputStream}
     * because we also need to know when {@code flush()} and {@code close()}
     * are invoked.
     */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private boolean flushed = false;
        private boolean closed = false;

        @Override public void write(int b) throws IOException {
            baos.write(b);
        }

        @Override public void write(byte[] b) throws IOException {
            baos.write(b);
        }

        @Override public void write(byte[] b, int off, int len) throws IOException {
            baos.write(b, off, len);
        }

        @Override public void flush() throws IOException {
            flushed = true;
            super.flush();
        }

        @Override public void close() throws IOException {
            closed = true;
            super.close();
        }

        public byte[] toByteArray() { return baos.toByteArray(); }
        public boolean isFlushed() { return flushed; }
        public boolean isClosed() { return closed; }
        public void reset() { baos.reset(); flushed = false; closed = false; }
    }

    /**
     * Test‑specific subclass exposing the protected {@code writeBytes} method
     * and allowing us to inject a custom {@link OutputStream}.
     */
    private static class TestableAppender extends OutputStreamAppender<String> {
        public void exposeWriteBytes(byte[] data) throws IOException {
            writeBytes(data);
        }
        public void exposeEncoderClose() {
            encoderClose();
        }
    }

    // -----------------------------------------------------------------
    // 1. start() behaviour when required components are missing / present
    // -----------------------------------------------------------------
    @Test
    public void testStartFailsWhenEncoderOrOutputStreamMissing() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setName("testAppender");
        // Neither encoder nor outputStream is set
        appender.start();
        assertFalse("Appender should NOT be started when required components are missing", appender.isStarted());

        // Set only encoder
        StringEncoder enc = new StringEncoder();
        appender.setEncoder(enc);
        appender.start();
        assertFalse("Appender should NOT be started when outputStream is missing", appender.isStarted());

        // Set only outputStream
        appender.setEncoder(null);
        appender.setOutputStream(new RecordingOutputStream());
        appender.start();
        assertFalse("Appender should NOT be started when encoder is missing", appender.isStarted());
    }

    @Test
    public void testStartSucceedsWhenEncoderAndOutputStreamArePresent() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setName("goodAppender");
        appender.setEncoder(new StringEncoder());
        appender.setOutputStream(new RecordingOutputStream());
        appender.start();
        assertTrue("Appender should be started when both encoder and outputStream are set", appender.isStarted());
    }

    // -----------------------------------------------------------------
    // 2. setLayout() creates a LayoutWrappingEncoder and stores the layout
    // -----------------------------------------------------------------
    @Test
    public void testSetLayoutCreatesLayoutWrappingEncoder() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        DummyLayout layout = new DummyLayout();
        appender.setLayout(layout);

        Encoder<String> enc = appender.getEncoder();
        assertNotNull("Encoder should not be null after setLayout", enc);
        assertTrue("Encoder should be a LayoutWrappingEncoder", enc instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) enc;
        assertSame("LayoutWrappingEncoder should contain the supplied layout", layout, lwe.getLayout());
    }

    // -----------------------------------------------------------------
    // 3. setOutputStream() initialises encoder (header) and closes previous stream
    // -----------------------------------------------------------------
    @Test
    public void testSetOutputStreamInitialisesEncoderHeader() throws Exception {
        TestableAppender appender = new TestableAppender();
        StringEncoder encoder = new StringEncoder();
        appender.setEncoder(encoder);

        RecordingOutputStream first = new RecordingOutputStream();
        appender.setOutputStream(first); // first call – no previous stream to close

        // Verify header was written
        assertArrayEquals("HEADER".getBytes(), first.toByteArray());

        // Verify that subsequent setOutputStream closes the previous stream
        RecordingOutputStream second = new RecordingOutputStream();
        appender.setOutputStream(second);
        assertTrue("First stream should be closed after second setOutputStream", first.isClosed());

        // Verify header written to second stream as well
        assertArrayEquals("HEADER".getBytes(), second.toByteArray());
    }

    // -----------------------------------------------------------------
    // 4. encoderClose() writes footer bytes
    // -----------------------------------------------------------------
    @Test
    public void testEncoderCloseWritesFooter() throws Exception {
        TestableAppender appender = new TestableAppender();
        StringEncoder encoder = new StringEncoder();
        RecordingOutputStream out = new RecordingOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(out);
        // start the appender to make it "started"
        appender.start();

        // Trigger close (which calls encoderClose internally)
        appender.stop();

        // Footer should be appended after the header
        byte[] expected = concat("HEADER".getBytes(), "FOOTER".getBytes());
        assertArrayEquals("Footer should be written on close", expected, out.toByteArray());
        assertTrue("Output stream must be closed after stop()", out.isClosed());
    }

    // -----------------------------------------------------------------
    // 5. writeBytes respects immediateFlush flag
    // -----------------------------------------------------------------
    @Test
    public void testWriteBytesRespectsImmediateFlush() throws Exception {
        TestableAppender appender = new TestableAppender();
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        // encoder is not needed for this test – we invoke writeBytes directly
        appender.exposeWriteBytes("DATA".getBytes());

        assertTrue("When immediateFlush is true, stream should be flushed", out.isFlushed());

        // reset and test with immediateFlush = false
        out.reset();
        appender.setImmediateFlush(false);
        appender.exposeWriteBytes("MORE".getBytes());

        assertFalse("When immediateFlush is false, stream should NOT be flushed", out.isFlushed());
    }

    // -----------------------------------------------------------------
    // 6. subAppend writes event, handles DeferredProcessingAware, and reacts to IOException
    // -----------------------------------------------------------------
    @Test
    public void testSubAppendProcessesDeferredEventAndWritesCorrectBytes() throws Exception {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        StringEncoder encoder = new StringEncoder();
        RecordingOutputStream out = new RecordingOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(out);
        appender.start();

        DeferredEvent event = new DeferredEvent();
        appender.doAppend(event); // triggers subAppend internally

        // verify that prepareForDeferredProcessing was called
        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing should be invoked", event.isPrepared());

        // Header + encoded event should be present
        byte[] expected = concat("HEADER".getBytes(), "EVENT:deferred-event".getBytes());
        assertArrayEquals("Encoded event plus header must be written", expected, out.toByteArray());
    }

    @Test
    public void testSubAppendHandlesIOExceptionAndStopsAppender() throws Exception {
        // Create an appender whose output stream throws IOException on write
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        StringEncoder encoder = new StringEncoder();
        OutputStream badStream = new OutputStream() {
            @Override public void write(int b) throws IOException { throw new IOException("boom"); }
        };

        appender.setEncoder(encoder);
        appender.setOutputStream(badStream);
        appender.start();

        // Append a simple event; we expect the appender to catch the exception and stop
        appender.doAppend("test");
        assertFalse("Appender should stop after IOException in subAppend", appender.isStarted());
    }

    // -----------------------------------------------------------------
    // 7. stop() closes the stream and delegates to super.stop()
    // -----------------------------------------------------------------
    @Test
    public void testStopClosesStreamAndStopsAppender() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        StringEncoder encoder = new StringEncoder();
        RecordingOutputStream out = new RecordingOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(out);
        appender.start();

        appender.stop();

        assertTrue("Output stream must be closed after stop()", out.isClosed());
        assertFalse("Appender must report not started after stop()", appender.isStarted());
    }

    // -----------------------------------------------------------------
    // Helper method to concatenate two byte arrays
    // -----------------------------------------------------------------
    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
