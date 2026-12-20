package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link OutputStreamAppender}.
 *
 * The tests use only the public API that is present in the supplied source
 * code and in the minimal set of dependency signatures.  No mocking framework
 * is used; concrete helper classes are defined inside the test class to
 * provide simple implementations of {@link Encoder} and {@link DeferredProcessingAware}.
 */
public class OutputStreamAppenderTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Simple {@link Encoder} implementation that records the bytes it is asked to write. */
    private static class SimpleStringEncoder implements Encoder<String> {

        private final byte[] header;
        private final byte[] footer;
        private final ByteArrayOutputStream encodeLog = new ByteArrayOutputStream();

        SimpleStringEncoder(String header, String footer) {
            this.header = header != null ? header.getBytes() : new byte[0];
            this.footer = footer != null ? footer.getBytes() : new byte[0];
        }

        @Override
        public byte[] headerBytes() {
            return header.clone();
        }

        @Override
        public byte[] footerBytes() {
            return footer.clone();
        }

        @Override
        public byte[] encode(String event) {
            byte[] bytes = ("EVT:" + event).getBytes();
            // keep a log of what was encoded – useful for assertions
            try {
                encodeLog.write(bytes);
            } catch (IOException ignored) { }
            return bytes;
        }

        // ----- LifeCycle ----------------------------------------------------
        @Override public void start() {}
        @Override public void stop() {}

        // ----- ContextAware -------------------------------------------------
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        /** Returns the raw bytes that have been passed through {@link #encode(String)}. */
        byte[] getEncodeLog() {
            return encodeLog.toByteArray();
        }
    }

    /** Simple {@link OutputStream} that records whether {@code flush()} and {@code close()} were invoked. */
    private static class TrackingOutputStream extends ByteArrayOutputStream {
        boolean flushed = false;
        boolean closed = false;

        @Override
        public void flush() throws IOException {
            flushed = true;
            super.flush();
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    /** Event that implements {@link DeferredProcessingAware}. */
    private static class DeferredEvent implements DeferredProcessingAware {
        final String payload;
        boolean prepared = false;

        DeferredEvent(String payload) {
            this.payload = payload;
        }

        @Override
        public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    /** Subclass of {@link OutputStreamAppender} exposing protected methods for testing. */
    private static class TestableAppender<E> extends OutputStreamAppender<E> {
        void invokeWriteByteArray(byte[] bytes) throws IOException {
            writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void startFailsWhenEncoderOrOutputStreamMissing() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setName("testAppender");
        // Neither encoder nor output stream is set.
        appender.start();
        assertFalse("Appender should not be started when required components are missing", appender.isStarted());

        // Set only encoder.
        appender = new OutputStreamAppender<>();
        appender.setName("testAppender");
        appender.setEncoder(new SimpleStringEncoder("HDR", "FTR"));
        appender.start();
        assertFalse(appender.isStarted());

        // Set only output stream.
        appender = new OutputStreamAppender<>();
        appender.setName("testAppender");
        appender.setOutputStream(new TrackingOutputStream());
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void startSucceedsWhenEncoderAndOutputStreamProvided() {
        TrackingOutputStream out = new TrackingOutputStream();
        SimpleStringEncoder enc = new SimpleStringEncoder("HDR", "FTR");
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setName("goodAppender");
        appender.setEncoder(enc);
        appender.setOutputStream(out);

        appender.start();
        assertTrue("Appender should be started when encoder and output stream are present", appender.isStarted());

        // Header bytes must have been written during start().
        String written = out.toString();
        assertTrue("Header should be written on start", written.startsWith("HDR"));
    }

    @Test
    public void encoderInitWritesHeader() throws Exception {
        TrackingOutputStream out = new TrackingOutputStream();
        SimpleStringEncoder enc = new SimpleStringEncoder("HEADER", null);
        TestableAppender<String> appender = new TestableAppender<>();
        appender.setEncoder(enc);
        appender.setOutputStream(out);
        // Directly invoke the protected encoderInit() via a public wrapper.
        appender.start(); // start() will call encoderInit()
        assertTrue(out.toString().contains("HEADER"));
    }

    @Test
    public void encoderCloseWritesFooter() throws Exception {
        TrackingOutputStream out = new TrackingOutputStream();
        SimpleStringEncoder enc = new SimpleStringEncoder(null, "FOOTER");
        TestableAppender<String> appender = new TestableAppender<>();
        appender.setEncoder(enc);
        appender.setOutputStream(out);
        appender.start();

        // Stop triggers encoderClose() before the stream is closed.
        appender.stop();

        // Even though the stream is closed, the underlying byte buffer still contains the footer.
        String content = out.toString();
        assertTrue("Footer should be present after stop()", content.contains("FOOTER"));
        assertTrue("Stream should have been closed", out.closed);
    }

    @Test
    public void setOutputStreamClosesPreviousAndWritesHeaderWhenStarted() {
        TrackingOutputStream first = new TrackingOutputStream();
        TrackingOutputStream second = new TrackingOutputStream();
        SimpleStringEncoder enc = new SimpleStringEncoder("H1", null);

        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setEncoder(enc);
        appender.setOutputStream(first);
        appender.start();

        // At this point, first stream contains the header.
        assertTrue(first.toString().contains("H1"));
        assertFalse(first.closed);

        // Replace the stream.
        appender.setOutputStream(second);

        // The first stream must be closed.
        assertTrue("First stream should be closed after setOutputStream", first.closed);
        // The second stream must contain the header (encoderInit called because appender is already started).
        assertTrue("Second stream should contain header after replacement", second.toString().contains("H1"));
    }

    @Test
    public void writeByteArrayToOutputStreamWithPossibleFlush_ImmediateFlushTrue() throws Exception {
        TrackingOutputStream out = new TrackingOutputStream();
        TestableAppender<String> appender = new TestableAppender<>();
        appender.setOutputStream(out);
        appender.setImmediateFlush(true);
        appender.start();

        byte[] data = "DATA".getBytes();
        appender.invokeWriteByteArray(data);

        assertArrayEquals("Bytes written must match", data, out.toByteArray());
        assertTrue("flush() must have been called when immediateFlush is true", out.flushed);
    }

    @Test
    public void writeByteArrayToOutputStreamWithPossibleFlush_ImmediateFlushFalse() throws Exception {
        TrackingOutputStream out = new TrackingOutputStream();
        TestableAppender<String> appender = new TestableAppender<>();
        appender.setOutputStream(out);
        appender.setImmediateFlush(false);
        appender.start();

        byte[] data = "DATA".getBytes();
        appender.invokeWriteByteArray(data);

        assertArrayEquals("Bytes written must match", data, out.toByteArray());
        assertFalse("flush() must NOT be called when immediateFlush is false", out.flushed);
    }

    @Test
    public void subAppendProcessesDeferredEventAndWritesEncodedBytes() {
        TrackingOutputStream out = new TrackingOutputStream();
        SimpleStringEncoder enc = new SimpleStringEncoder(null, null);
        OutputStreamAppender<DeferredEvent> appender = new OutputStreamAppender<>();
        appender.setEncoder(enc);
        appender.setOutputStream(out);
        appender.start();

        DeferredEvent ev = new DeferredEvent("payload");
        appender.doAppend(ev); // triggers append → subAppend

        // verify that prepareForDeferredProcessing was called
        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing should be invoked", ev.prepared);

        // verify that the encoded bytes are present in the output stream
        String written = out.toString();
        assertTrue("Encoded event should be written to the stream", written.contains("EVT:payload"));
    }

    @Test
    public void subAppendIOExceptionPutsAppenderInStoppedState() {
        // Encoder that deliberately throws IOException during encode()
        Encoder<String> badEncoder = new Encoder<String>() {
            @Override public byte[] headerBytes() { return new byte[0]; }
            @Override public byte[] footerBytes() { return new byte[0]; }
            @Override public byte[] encode(String event) { throw new RuntimeException(new IOException("boom")); }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        TrackingOutputStream out = new TrackingOutputStream();
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setEncoder(badEncoder);
        appender.setOutputStream(out);
        appender.start();

        // Append a message – encode() will throw.
        appender.doAppend("msg");

        // The appender must have transitioned to the stopped state.
        assertFalse("Appender should be stopped after an IOException in subAppend", appender.isStarted());
    }

    @Test
    public void writeBytesIgnoresNullOrEmptyArray() throws Exception {
        TrackingOutputStream out = new TrackingOutputStream();
        TestableAppender<String> appender = new TestableAppender<>();
        appender.setOutputStream(out);
        appender.start();

        // Null array – nothing should happen, no exception.
        appender.invokeWriteByteArray(null);
        assertEquals(0, out.size());

        // Empty array – nothing should happen.
        appender.invokeWriteByteArray(new byte[0]);
        assertEquals(0, out.size());
    }

    @Test
    public void getEncoderAndSetEncoderWork() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleStringEncoder enc = new SimpleStringEncoder("H", "F");
        appender.setEncoder(enc);
        assertSame("getEncoder should return the encoder that was set", enc, appender.getEncoder());
    }

    @Test
    public void immediateFlushGetterSetterWork() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        assertTrue("Default immediateFlush is true", appender.isImmediateFlush());

        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush());

        appender.setImmediateFlush(true);
        assertTrue(appender.isImmediateFlush());
    }
}
