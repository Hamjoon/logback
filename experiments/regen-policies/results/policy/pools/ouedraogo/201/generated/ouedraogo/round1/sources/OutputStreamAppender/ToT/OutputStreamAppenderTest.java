package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusBase;


import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Layout;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OutputStreamAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Lifecycle start/stop handling (including error paths)</li>
 *   <li>Header/footer emission via the encoder</li>
 *   <li>setLayout → LayoutWrappingEncoder conversion</li>
 *   <li>Appending events (normal, DeferredProcessingAware, and I/O failure)</li>
 *   <li>Immediate‑flush behaviour</li>
 *   <li>setOutputStream after the appender has already started</li>
 * </ul>
 *
 * Only public APIs and concrete classes available in the supplied source are used.
 */
public class OutputStreamAppenderTest {

    private OutputStreamAppender<String> appender;
    private RecordingOutputStream recordingOs;
    private SimpleStringEncoder encoder;
    private SimpleContext context;

    @Before
    public void setUp() {
        appender = new OutputStreamAppender<>();
        recordingOs = new RecordingOutputStream();
        encoder = new SimpleStringEncoder();
        context = new SimpleContext();
        appender.setContext(context);
        appender.setEncoder(encoder);
        appender.setOutputStream(recordingOs);
    }

    @After
    public void tearDown() {
        // Ensure the appender is stopped so that resources are released.
        appender.stop();
    }

    /* -------------------------------------------------------------
     *  Helper classes – simple concrete implementations required
     * ------------------------------------------------------------- */

    /** Simple {@link Context} that records added {@link Status} objects. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addObject(Object o) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /** Very small {@link StatusManager} that just stores statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleInfoStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleInfoStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleWarnStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleWarnStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleErrorStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleErrorStatus(msg, ex)); }
        @Override public void add(Status status) { statuses.add(status); }
        @Override public void reset() { statuses.clear(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public void addAll(List<Status> statusList) { statuses.addAll(statusList); }
        @Override public void addFilter(StatusFilter filter) {}
        @Override public void clear() { statuses.clear(); }
        @Override public void setLevel(Level level) {}
        @Override public Level getLevel() { return Level.ALL; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public void add(Status status) { statuses.add(status); }
    }

    /** Minimal implementations of the three concrete Status types. */
    private static class SimpleInfoStatus extends StatusBase {
        SimpleInfoStatus(String msg) { super(msg, null); }
        SimpleInfoStatus(String msg, Throwable t) { super(msg, null, t); }
    }
    private static class SimpleWarnStatus extends StatusBase {
        SimpleWarnStatus(String msg) { super(msg, null); }
        SimpleWarnStatus(String msg, Throwable t) { super(msg, null, t); }
    }
    private static class SimpleErrorStatus extends StatusBase {
        SimpleErrorStatus(String msg) { super(msg, null); }
        SimpleErrorStatus(String msg, Throwable t) { super(msg, null, t); }
    }

    /** Encoder that simply writes a UTF‑8 representation of the string. */
    private static class SimpleStringEncoder extends ContextAwareBase implements Encoder<String> {

        private static final byte[] HEADER = "HDR".getBytes(StandardCharsets.UTF_8);
        private static final byte[] FOOTER = "FTR".getBytes(StandardCharsets.UTF_8);

        @Override public byte[] headerBytes() { return HEADER; }
        @Override public byte[] footerBytes() { return FOOTER; }
        @Override public byte[] encode(String event) { return event.getBytes(StandardCharsets.UTF_8); }

        // LifeCycle methods – no‑op for the test
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** Layout that produces a constant string – used only for setLayout tests. */
    private static class SimpleLayout implements Layout<String> {
        private final String fixed = "layout-output";

        @Override public String doLayout(String event) { return fixed; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
    }

    /** Event that also implements {@link DeferredProcessingAware}. */
    private static class DeferredEvent implements DeferredProcessingAware {
        boolean prepared = false;
        final String payload;
        DeferredEvent(String payload) { this.payload = payload; }
        @Override public void prepareForDeferredProcessing() { prepared = true; }
        @Override public String toString() { return payload; }
    }

    /** OutputStream that records writes, flushes and can be configured to throw on write. */
    private static class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        private boolean closed = false;
        private boolean flushCalled = false;
        private boolean failOnWrite = false;

        void setFailOnWrite(boolean fail) { this.failOnWrite = fail; }

        @Override public void write(int b) throws IOException {
            if (failOnWrite) throw new IOException("forced failure");
            baos.write(b);
        }

        @Override public void write(byte[] b, int off, int len) throws IOException {
            if (failOnWrite) throw new IOException("forced failure");
            baos.write(b, off, len);
        }

        @Override public void flush() {
            flushCalled = true;
        }

        @Override public void close() {
            closed = true;
        }

        byte[] toByteArray() { return baos.toByteArray(); }
        boolean isClosed() { return closed; }
        boolean isFlushCalled() { return flushCalled; }
    }

    /* -------------------------------------------------------------
     *  1. Lifecycle – start() error handling
     * ------------------------------------------------------------- */

    @Test
    public void startFailsWhenEncoderMissing() {
        OutputStreamAppender<String> a = new OutputStreamAppender<>();
        a.setContext(context);
        a.setOutputStream(new ByteArrayOutputStream()); // encoder is null
        a.start();
        assertFalse("Appender must not be started when encoder is missing", a.isStarted());
    }

    @Test
    public void startFailsWhenOutputStreamMissing() {
        OutputStreamAppender<String> a = new OutputStreamAppender<>();
        a.setContext(context);
        a.setEncoder(encoder); // outputStream is null
        a.start();
        assertFalse("Appender must not be started when outputStream is missing", a.isStarted());
    }

    @Test
    public void successfulStartWritesHeader() {
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        byte[] written = recordingOs.toByteArray();
        assertArrayEquals("Header bytes must be written on start",
                SimpleStringEncoder.HEADER, written);
    }

    /* -------------------------------------------------------------
     *  2. setLayout → LayoutWrappingEncoder conversion
     * ------------------------------------------------------------- */

    @Test
    public void setLayoutCreatesLayoutWrappingEncoder() {
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);

        Encoder<String> enc = appender.getEncoder();
        assertTrue("Encoder must be a LayoutWrappingEncoder after setLayout",
                enc instanceof LayoutWrappingEncoder);

        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) enc;
        assertSame("The layout inside LayoutWrappingEncoder must be the one supplied",
                layout, lwe.getLayout());
    }

    /* -------------------------------------------------------------
     *  3. append() normal path (header already written)
     * ------------------------------------------------------------- */

    @Test
    public void appendWritesEncodedEvent() {
        appender.start(); // writes header
        appender.doAppend("hello");

        byte[] all = recordingOs.toByteArray();
        // Expected: HEADER + "hello"
        byte[] expected = concat(SimpleStringEncoder.HEADER, "hello".getBytes(StandardCharsets.UTF_8));
        assertArrayEquals("Encoded event must be written after the header", expected, all);
    }

    /* -------------------------------------------------------------
     *  4. immediateFlush behaviour
     * ------------------------------------------------------------- */

    @Test
    public void immediateFlushTrueFlushesStream() {
        appender.setImmediateFlush(true);
        appender.start();
        appender.doAppend("x");
        assertTrue("Flush must be called when immediateFlush=true", recordingOs.isFlushCalled());
    }

    @Test
    public void immediateFlushFalseDoesNotFlush() {
        appender.setImmediateFlush(false);
        appender.start();
        appender.doAppend("x");
        assertFalse("Flush must NOT be called when immediateFlush=false", recordingOs.isFlushCalled());
    }

    /* -------------------------------------------------------------
     *  5. stop() writes footer and closes the stream
     * ------------------------------------------------------------- */

    @Test
    public void stopWritesFooterAndClosesStream() {
        appender.start();
        appender.stop();

        assertFalse("Appender must be stopped", appender.isStarted());

        byte[] all = recordingOs.toByteArray();
        // HEADER + FOOTER (no events written)
        byte[] expected = concat(SimpleStringEncoder.HEADER, SimpleStringEncoder.FOOTER);
        assertArrayEquals("Footer must be written on stop", expected, all);
        assertTrue("Underlying OutputStream must be closed", recordingOs.isClosed());
    }

    /* -------------------------------------------------------------
     *  6. setOutputStream after start writes new header
     * ------------------------------------------------------------- */

    @Test
    public void setOutputStreamAfterStartWritesHeaderOnNewStream() {
        appender.start(); // first stream gets header
        RecordingOutputStream second = new RecordingOutputStream();
        appender.setOutputStream(second); // appender is already started

        // The second stream should contain only the header (no duplicate header on first stream)
        assertArrayEquals("Second stream must receive header after setOutputStream",
                SimpleStringEncoder.HEADER, second.toByteArray());
    }

    /* -------------------------------------------------------------
     *  7. DeferredProcessingAware handling
     * ------------------------------------------------------------- */

    @Test
    public void subAppendCallsPrepareForDeferredProcessing() {
        appender.start();
        DeferredEvent event = new DeferredEvent("msg");
        appender.doAppend(event);
        assertTrue("prepareForDeferredProcessing must be invoked", event.prepared);
        // Verify that the encoded payload is present after the header
        byte[] expected = concat(SimpleStringEncoder.HEADER, "msg".getBytes(StandardCharsets.UTF_8));
        assertArrayEquals(expected, recordingOs.toByteArray());
    }

    /* -------------------------------------------------------------
     *  8. IOException during write stops the appender
     * ------------------------------------------------------------- */

    @Test
    public void ioExceptionDuringWriteStopsAppender() {
        // Force the output stream to throw on any write
        recordingOs.setFailOnWrite(true);
        appender.start(); // header write will also fail, causing start to stop the appender
        assertFalse("Appender should not stay started after write failure", appender.isStarted());

        // Verify that an ErrorStatus was recorded
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        boolean foundError = statuses.stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("IO failure"));
        assertTrue("An ErrorStatus describing the I/O failure must be present", foundError);
    }

    /* -------------------------------------------------------------
     *  9. encoderInit IOException handling (simulated via failing stream)
     * ------------------------------------------------------------- */

    @Test
    public void encoderInitIOExceptionPutsAppenderInStoppedState() {
        // Create a fresh appender with a failing stream (throws on header write)
        RecordingOutputStream failingOs = new RecordingOutputStream();
        failingOs.setFailOnWrite(true);
        OutputStreamAppender<String> a = new OutputStreamAppender<>();
        a.setContext(context);
        a.setEncoder(encoder);
        a.setOutputStream(failingOs);
        a.start(); // header write fails

        assertFalse("Appender must be stopped when encoderInit throws", a.isStarted());

        // Check that an ErrorStatus was added
        boolean found = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to initialize encoder"));
        assertTrue("ErrorStatus for encoder initialization failure must be recorded", found);
    }

    /* -------------------------------------------------------------
     *  10. encoderClose IOException handling (simulated via failing stream)
     * ------------------------------------------------------------- */

    @Test
    public void encoderCloseIOExceptionStopsAppender() {
        // Normal start
        appender.start();

        // Make the stream fail on footer write
        recordingOs.setFailOnWrite(true);
        // Invoke stop which will call encoderClose()
        appender.stop();

        // The appender should already be stopped; we just verify that the status manager recorded the error
        boolean found = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to write footer"));
        assertTrue("ErrorStatus for footer write failure must be recorded", found);
    }

    /* -------------------------------------------------------------
     *  Utility method for concatenating byte arrays
     * ------------------------------------------------------------- */
    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
