package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Comprehensive JUnit‑4 test suite for {@link OutputStreamAppender}.
 * The tests use only concrete classes that can be instantiated directly
 * (no mocking or subclassing of library abstract types).
 */
public class OutputStreamAppenderTest {

    /* -------------------------------------------------------------
     * Helper implementations – these are tiny concrete classes that
     * fulfil the library interfaces required for the tests.
     * ------------------------------------------------------------- */

    /** Simple {@link Context} implementation that records {@link Status} objects. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // The remaining methods of the Context interface are not used by the
        // tests – they are provided with empty implementations.
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void putProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public java.util.Properties getCopyOfPropertyMap() { return new java.util.Properties(); }
    }

    /** Simple {@link StatusManager} that stores received {@link Status} objects. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        // Unused API – empty implementations
        @Override public void add(Status status, int i) {}
        @Override public void addAll(List<Status> statusList) {}
        @Override public void addAll(List<Status> statusList, int i) {}
        @Override public void addAll(StatusManager sm) {}
        @Override public void addAll(StatusManager sm, int i) {}
        @Override public void addAll(Iterator<Status> iterator) {}
        @Override public void addAll(Iterator<Status> iterator, int i) {}
        @Override public List<Status> getCopyOfStatusList(int i) { return getCopyOfStatusList(); }
    }

    /** Very small {@link Encoder} that writes deterministic byte arrays. */
    static class SimpleEncoder implements Encoder<String> {
        private Context context;

        @Override public byte[] headerBytes() { return "HDR".getBytes(StandardCharsets.UTF_8); }
        @Override public byte[] encode(String event) { return ("MSG:" + event).getBytes(StandardCharsets.UTF_8); }
        @Override public byte[] footerBytes() { return "FTR".getBytes(StandardCharsets.UTF_8); }

        // LifeCycle methods – no‑op
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // ContextAware methods
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Encoder that throws an {@link IOException} on {@link #encode(Object)}. */
    static class FaultyEncoder implements Encoder<String> {
        private Context context;

        @Override public byte[] headerBytes() { return new byte[0]; }
        @Override public byte[] encode(String event) throws IOException { throw new IOException("forced"); }
        @Override public byte[] footerBytes() { return new byte[0]; }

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

    /** Minimal {@link Layout} implementation – simply returns the event string. */
    static class SimpleLayout implements Layout<String> {
        private Context context;
        @Override public String doLayout(String event) { return event; }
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

    /** Event that implements {@link DeferredProcessingAware} – records if it was prepared. */
    static class DeferredEvent implements DeferredProcessingAware {
        private boolean prepared = false;
        @Override public void prepareForDeferredProcessing() { prepared = true; }
        public boolean isPrepared() { return prepared; }
    }

    /** OutputStream that records writes, flushes and close calls. */
    static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private int flushCount = 0;
        private boolean closed = false;

        @Override public void write(int b) throws IOException { delegate.write(b); }
        @Override public void write(byte[] b, int off, int len) throws IOException { delegate.write(b, off, len); }
        @Override public void flush() throws IOException { flushCount++; super.flush(); }
        @Override public void close() throws IOException { closed = true; super.close(); }

        public byte[] toByteArray() { return delegate.toByteArray(); }
        public int getFlushCount() { return flushCount; }
        public boolean isClosed() { return closed; }
    }

    /** Test subclass exposing protected methods for direct invocation. */
    static class TestableAppender extends OutputStreamAppender<String> {
        public void invokeWriteBytes(byte[] data) throws IOException {
            super.writeBytes(data);
        }

        public void invokeWriteByteArrayToOutputStreamWithPossibleFlush(byte[] data) throws IOException {
            super.writeByteArrayToOutputStreamWithPossibleFlush(data);
        }

        public byte[] getCurrentOutput() {
            OutputStream os = getOutputStream();
            if (os instanceof ByteArrayOutputStream) {
                return ((ByteArrayOutputStream) os).toByteArray();
            }
            if (os instanceof RecordingOutputStream) {
                return ((RecordingOutputStream) os).toByteArray();
            }
            return new byte[0];
        }
    }

    /* -------------------------------------------------------------
     * 1. start() – normal operation
     * ------------------------------------------------------------- */
    @Test
    public void testStartSuccessful() {
        TestableAppender appender = new TestableAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.setEncoder(new SimpleEncoder());
        appender.setOutputStream(new ByteArrayOutputStream());

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // no error status should have been added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertTrue("No error status expected", statuses.stream().noneMatch(s -> s instanceof ErrorStatus));
    }

    /* -------------------------------------------------------------
     * 2. start() – missing encoder
     * ------------------------------------------------------------- */
    @Test
    public void testStartFailsWhenEncoderMissing() {
        TestableAppender appender = new TestableAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.setOutputStream(new ByteArrayOutputStream());

        appender.start();

        assertFalse("Appender must not start without encoder", appender.isStarted());
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class)));
        assertTrue(statuses.stream()
                .anyMatch(s -> s.getMessage().contains("No encoder set")));
    }

    /* -------------------------------------------------------------
     * 3. start() – missing output stream
     * ------------------------------------------------------------- */
    @Test
    public void testStartFailsWhenOutputStreamMissing() {
        TestableAppender appender = new TestableAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.setEncoder(new SimpleEncoder());

        appender.start();

        assertFalse("Appender must not start without output stream", appender.isStarted());
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertThat(statuses, Matchers.hasItem(Matchers.instanceOf(ErrorStatus.class)));
        assertTrue(statuses.stream()
                .anyMatch(s -> s.getMessage().contains("No output stream set")));
    }

    /* -------------------------------------------------------------
     * 4. setLayout() – should wrap layout and emit warnings
     * ------------------------------------------------------------- */
    @Test
    public void testSetLayoutWrapsIntoLayoutWrappingEncoderAndAddsWarnings() {
        TestableAppender appender = new TestableAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        SimpleLayout layout = new SimpleLayout();

        appender.setLayout(layout);

        assertTrue("Encoder must be a LayoutWrappingEncoder after setLayout",
                appender.getEncoder() instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<?> lwe = (LayoutWrappingEncoder<?>) appender.getEncoder();
        assertSame("Wrapped layout must be the one supplied", layout, lwe.getLayout());

        // Verify that three warnings were added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        long warnCount = statuses.stream()
                .filter(s -> s.getMessage() != null && s.getMessage().contains("appender no longer admits a layout"))
                .count();
        assertEquals("Exactly three warnings expected from setLayout", 3, warnCount);
    }

    /* -------------------------------------------------------------
     * 5. encoderInit – header bytes are written when setOutputStream is called
     * ------------------------------------------------------------- */
    @Test
    public void testEncoderInitWritesHeader() throws IOException {
        TestableAppender appender = new TestableAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        SimpleEncoder encoder = new SimpleEncoder();
        appender.setEncoder(encoder);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos); // this triggers encoderInit

        byte[] written = baos.toByteArray();
        assertArrayEquals("Header must be written on output stream", encoder.headerBytes(), written);
    }

    /* -------------------------------------------------------------
     * 6. encoderClose – footer bytes are written on closeOutputStream()
     * ------------------------------------------------------------- */
    @Test
    public void testEncoderCloseWritesFooterAndClosesStream() throws IOException {
        TestableAppender appender = new TestableAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        SimpleEncoder encoder = new SimpleEncoder();
        appender.setEncoder(encoder);
        RecordingOutputStream ros = new RecordingOutputStream();

        appender.setOutputStream(ros);
        appender.start(); // start so that stop() will invoke closeOutputStream()
        appender.stop();

        // Header + Footer must be present
        byte[] expected = concat(encoder.headerBytes(), encoder.footerBytes());
        assertArrayEquals("Header + Footer must be written before stream is closed", expected, ros.toByteArray());
        assertTrue("Underlying stream must be closed after stop()", ros.isClosed());
    }

    /* -------------------------------------------------------------
     * 7. immediateFlush behavior
     * ------------------------------------------------------------- */
    @Test
    public void testImmediateFlushControlsFlushInvocation() throws IOException {
        TestableAppender appender = new TestableAppender();
        RecordingOutputStream ros = new RecordingOutputStream();

        // Case A – immediateFlush = true (default)
        appender.setOutputStream(ros);
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush("data".getBytes(StandardCharsets.UTF_8));
        assertEquals("Flush should be called once when immediateFlush is true", 1, ros.getFlushCount());

        // Reset for next case
        ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.setImmediateFlush(false);
        appender.invokeWriteByteArrayToOutputStreamWithPossibleFlush("data".getBytes(StandardCharsets.UTF_8));
        assertEquals("Flush must NOT be called when immediateFlush is false", 0, ros.getFlushCount());
    }

    /* -------------------------------------------------------------
     * 8. subAppend – DeferredProcessingAware preparation
     * ------------------------------------------------------------- */
    @Test
    public void testSubAppendInvokesDeferredProcessing() throws IOException {
        TestableAppender appender = new TestableAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        SimpleEncoder encoder = new SimpleEncoder();
        appender.setEncoder(encoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();

        DeferredEvent event = new DeferredEvent();
        appender.doAppend(event); // triggers subAppend

        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing must be called", event.isPrepared());

        // Verify that the encoded payload is present after the header
        byte[] expected = concat(encoder.headerBytes(),
                encoder.encode(event.toString()));
        assertArrayEquals("Encoded event must be written after header", expected, baos.toByteArray());
    }

    /* -------------------------------------------------------------
     * 9. subAppend – IOException handling (encoder.encode throws)
     * ------------------------------------------------------------- */
    @Test
    public void testSubAppendHandlesIOExceptionAndStopsAppender() {
        TestableAppender appender = new TestableAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        FaultyEncoder faulty = new FaultyEncoder();
        appender.setEncoder(faulty);
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.start();

        // invoke doAppend – this will cause encode() to throw IOException
        appender.doAppend("any message");

        assertFalse("Appender must stop after IOException in subAppend", appender.isStarted());
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertTrue("An ErrorStatus describing the IO failure must be present",
                statuses.stream().anyMatch(s -> s instanceof ErrorStatus &&
                        s.getMessage().contains("IO failure in appender")));
    }

    /* -------------------------------------------------------------
     * 10. stop() – ensures proper shutdown sequence
     * ------------------------------------------------------------- */
    @Test
    public void testStopClosesStreamAndMarksAppenderStopped() {
        TestableAppender appender = new TestableAppender();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        SimpleEncoder encoder = new SimpleEncoder();
        appender.setEncoder(encoder);
        RecordingOutputStream ros = new RecordingOutputStream();
        appender.setOutputStream(ros);
        appender.start();

        appender.stop();

        assertFalse("Appender must be stopped after stop()", appender.isStarted());
        assertTrue("Underlying stream must be closed after stop()", ros.isClosed());
    }

    /* -------------------------------------------------------------
     * Utility method for concatenating byte arrays
     * ------------------------------------------------------------- */
    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
