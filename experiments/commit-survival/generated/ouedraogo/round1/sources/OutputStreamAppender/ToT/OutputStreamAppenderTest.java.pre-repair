package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class OutputStreamAppenderTest {

    /* -------------------------------------------------------------
     * Helper implementations used throughout the test suite
     * ------------------------------------------------------------- */

    /** A very small {@link Context} implementation – only the parts needed
     *  for the tests (status manager). */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void addObject(Object o) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void addProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void reset() {}
    }

    /** Minimal {@link StatusManager} that just records added statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final java.util.ArrayList<Status> statuses = new java.util.ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(statuses); }
        @Override public List<Status> getCopyOfStatusList(int filter) { return getCopyOfStatusList(); }
        @Override public void addInfo(String msg) { add(new ErrorStatus(msg, this)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new ErrorStatus(msg, this, ex)); }
        @Override public void addWarn(String msg) { add(new ErrorStatus(msg, this)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new ErrorStatus(msg, this, ex)); }
        @Override public void addError(String msg) { add(new ErrorStatus(msg, this)); }
        @Override public void addError(String msg, Throwable ex) { add(new ErrorStatus(msg, this, ex)); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, long l) { add(status); }
        @Override public void clear() { statuses.clear(); }
    }

    /** Simple {@link Encoder} that works with {@link String} events. */
    private static class StringEncoder implements Encoder<String> {
        private Context context;
        private boolean started = false;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public byte[] headerBytes() { return "HEADER".getBytes(StandardCharsets.UTF_8); }
        @Override public byte[] footerBytes() { return "FOOTER".getBytes(StandardCharsets.UTF_8); }
        @Override public byte[] encode(String event) { return ("EVENT:" + event).getBytes(StandardCharsets.UTF_8); }
    }

    /** Simple {@link Layout} that just returns a constant string. */
    private static class SimpleLayout implements Layout<String> {
        private Context context;
        private boolean started = false;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public String doLayout(String event) { return "LAYOUT:" + event; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
    }

    /** Event that implements {@link DeferredProcessingAware} to verify that
     *  {@code prepareForDeferredProcessing()} is invoked. */
    private static class DeferredEvent implements DeferredProcessingAware {
        private boolean prepared = false;
        private final String payload;

        DeferredEvent(String payload) { this.payload = payload; }

        @Override public void prepareForDeferredProcessing() { prepared = true; }

        public boolean isPrepared() { return prepared; }
        @Override public String toString() { return payload; }
    }

    /** OutputStream that records whether {@code flush()} was called and can be
     *  forced to throw an {@link IOException} on write. */
    private static class TrackingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean flushCalled = false;
        private boolean failOnWrite = false;

        void setFailOnWrite(boolean fail) { this.failOnWrite = fail; }
        boolean isFlushCalled() { return flushCalled; }
        byte[] toByteArray() { return delegate.toByteArray(); }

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

        @Override public void flush() throws IOException {
            flushCalled = true;
            delegate.flush();
        }

        @Override public void close() throws IOException {
            delegate.close();
        }
    }

    /* -------------------------------------------------------------
     * 1. getOutputStream()
     * ------------------------------------------------------------- */
    @Test
    public void testGetOutputStream_returnsConfiguredStream() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        assertSame("getOutputStream should return the stream passed to setOutputStream",
                baos, appender.getOutputStream());
    }

    /* -------------------------------------------------------------
     * 2. start()
     * ------------------------------------------------------------- */
    @Test
    public void testStartFailsWhenEncoderMissing() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.setName("testAppender");
        appender.start();
        assertFalse("Appender must not be started when encoder is missing", appender.isStarted());

        // an ErrorStatus should have been added
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        assertTrue("At least one status should be recorded",
                statuses.stream().anyMatch(s -> s instanceof ErrorStatus));
    }

    @Test
    public void testStartSucceedsWhenEncoderAndStreamPresent() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setEncoder(new StringEncoder());
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.start();
        assertTrue("Appender should be started when encoder and stream are set", appender.isStarted());
    }

    /* -------------------------------------------------------------
     * 3. setLayout()
     * ------------------------------------------------------------- */
    @Test
    public void testSetLayoutWrapsIntoLayoutWrappingEncoder() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        assertNotNull("Encoder must be set after calling setLayout", appender.getEncoder());
        assertTrue("Encoder must be a LayoutWrappingEncoder after setLayout",
                appender.getEncoder() instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) appender.getEncoder();
        assertSame("The layout passed to setLayout must be wrapped", layout, lwe.getLayout());
    }

    /* -------------------------------------------------------------
     * 4. setOutputStream() – normal flow (header written)
     * ------------------------------------------------------------- */
    @Test
    public void testSetOutputStreamInitialisesEncoderAndWritesHeader() throws IOException {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        StringEncoder encoder = new StringEncoder();
        appender.setEncoder(encoder);
        TrackingOutputStream tos = new TrackingOutputStream();

        // setOutputStream triggers encoderInit which writes the header
        appender.setOutputStream(tos);
        byte[] written = tos.toByteArray();
        assertArrayEquals("Header must be written to the stream during setOutputStream",
                encoder.headerBytes(), written);
    }

    /* -------------------------------------------------------------
     * 5. setOutputStream() – IOException while writing header
     * ------------------------------------------------------------- */
    @Test
    public void testSetOutputStreamHandlesIOExceptionDuringHeaderWrite() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        StringEncoder encoder = new StringEncoder();
        appender.setEncoder(encoder);
        TrackingOutputStream tos = new TrackingOutputStream();
        tos.setFailOnWrite(true); // force failure on header write

        appender.setOutputStream(tos);
        // the appender should have been stopped (started flag cleared)
        assertFalse("Appender should not be started after header write failure", appender.isStarted());

        // an ErrorStatus must be recorded
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.stream().anyMatch(s -> s instanceof ErrorStatus));
    }

    /* -------------------------------------------------------------
     * 6. writeByteArrayToOutputStreamWithPossibleFlush()
     * ------------------------------------------------------------- */
    @Test
    public void testWriteByteArrayFlushesWhenImmediateFlushIsTrue() throws IOException {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        TrackingOutputStream tos = new TrackingOutputStream();
        appender.setOutputStream(tos);
        appender.setImmediateFlush(true);
        byte[] data = "DATA".getBytes(StandardCharsets.UTF_8);
        // directly invoke the protected method via reflection
        try {
            java.lang.reflect.Method m = OutputStreamAppender.class
                    .getDeclaredMethod("writeByteArrayToOutputStreamWithPossibleFlush", byte[].class);
            m.setAccessible(true);
            m.invoke(appender, data);
        } catch (Exception e) {
            fail("Reflection call failed: " + e);
        }
        assertArrayEquals("Written bytes must match input", data, tos.toByteArray());
        assertTrue("flush() must be called when immediateFlush is true", tos.isFlushCalled());
    }

    @Test
    public void testWriteByteArrayDoesNotFlushWhenImmediateFlushIsFalse() throws IOException {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        TrackingOutputStream tos = new TrackingOutputStream();
        appender.setOutputStream(tos);
        appender.setImmediateFlush(false);
        byte[] data = "DATA".getBytes(StandardCharsets.UTF_8);
        // invoke protected method via reflection
        try {
            java.lang.reflect.Method m = OutputStreamAppender.class
                    .getDeclaredMethod("writeByteArrayToOutputStreamWithPossibleFlush", byte[].class);
            m.setAccessible(true);
            m.invoke(appender, data);
        } catch (Exception e) {
            fail("Reflection call failed: " + e);
        }
        assertArrayEquals("Written bytes must match input", data, tos.toByteArray());
        assertFalse("flush() must NOT be called when immediateFlush is false", tos.isFlushCalled());
    }

    /* -------------------------------------------------------------
     * 7. subAppend() – normal flow and DeferredProcessingAware handling
     * ------------------------------------------------------------- */
    @Test
    public void testSubAppendWritesEventAndCallsPrepareForDeferredProcessing() throws IOException {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        StringEncoder encoder = new StringEncoder();
        appender.setEncoder(encoder);
        TrackingOutputStream tos = new TrackingOutputStream();
        appender.setOutputStream(tos);
        appender.start();

        DeferredEvent event = new DeferredEvent("my-event");
        appender.doAppend(event); // triggers append -> subAppend

        // Verify that the encoder wrote the encoded event
        byte[] expected = encoder.encode(event.toString());
        byte[] actual = tos.toByteArray();
        // The stream already contains the header; strip it for comparison
        byte[] withoutHeader = java.util.Arrays.copyOfRange(actual, encoder.headerBytes().length, actual.length);
        assertArrayEquals("Encoded event bytes must be written", expected, withoutHeader);

        // Verify that DeferredProcessingAware was prepared
        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing must be called", event.isPrepared());
    }

    /* -------------------------------------------------------------
     * 8. subAppend() – IOException handling (appender stops)
     * ------------------------------------------------------------- */
    @Test
    public void testSubAppendStopsAppenderOnIOException() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        StringEncoder encoder = new StringEncoder();
        appender.setEncoder(encoder);
        TrackingOutputStream tos = new TrackingOutputStream();
        tos.setFailOnWrite(true); // force exception on any write (header already written)
        appender.setOutputStream(tos);
        appender.start();

        // The first write (header) succeeded; the next write (event) will fail
        appender.doAppend("boom");
        assertFalse("Appender must be stopped after IOException in subAppend", appender.isStarted());

        // An ErrorStatus should have been recorded
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.stream().anyMatch(s -> s instanceof ErrorStatus));
    }

    /* -------------------------------------------------------------
     * 9. stop() – ensures stream and encoder footer are written
     * ------------------------------------------------------------- */
    @Test
    public void testStopWritesFooterAndClosesStream() throws IOException {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        StringEncoder encoder = new StringEncoder();
        appender.setEncoder(encoder);
        TrackingOutputStream tos = new TrackingOutputStream();
        appender.setOutputStream(tos);
        appender.start();

        // Append a single event to have some content after the header
        appender.doAppend("event");
        // Now stop the appender
        appender.stop();

        // The stream should now contain header + encoded event + footer
        byte[] full = tos.toByteArray();
        int headerLen = encoder.headerBytes().length;
        int footerLen = encoder.footerBytes().length;
        assertEquals("Total length must match header+event+footer",
                headerLen + encoder.encode("event").length + footerLen,
                full.length);

        // Verify footer is at the end
        byte[] footerFromStream = java.util.Arrays.copyOfRange(full,
                full.length - footerLen, full.length);
        assertArrayEquals("Footer must be written on stop()", encoder.footerBytes(), footerFromStream);
    }

    /* -------------------------------------------------------------
     * 10. Getter / Setter sanity checks
     * ------------------------------------------------------------- */
    @Test
    public void testGetSetEncoderAndImmediateFlush() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        StringEncoder enc = new StringEncoder();
        appender.setEncoder(enc);
        assertSame(enc, appender.getEncoder());

        assertTrue("Default immediateFlush should be true", appender.isImmediateFlush());
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush());
    }
}
