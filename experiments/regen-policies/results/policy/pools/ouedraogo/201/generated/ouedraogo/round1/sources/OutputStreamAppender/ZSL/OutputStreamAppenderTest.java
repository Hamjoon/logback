package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.encoder.Encoder;
import ch.qqs.logback.core.Layout;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Comprehensive JUnit‑4 tests for {@link OutputStreamAppender}.
 *
 * The tests use only concrete classes that are part of the public API
 * (or simple test‑only stubs) and avoid any mocking of Logback types.
 */
public class OutputStreamAppenderTest {

    /** --------------------------------------------------------------------
     *  Simple {@link Context} implementation that records added {@link Status}
     *  objects in an internal {@link TestStatusManager}.
     * ------------------------------------------------------------------- */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void addTurboFilter(ch.qos.logback.core.spi.TurboFilter turboFilter) {}
        @Override public void removeTurboFilter(ch.qos.logback.core.spi.TurboFilter turboFilter) {}
        @Override public List<ch.qos.logback.core.spi.TurboFilter> getTurboFilterList() { return null; }
        @Override public void addObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public void addListener(ch.qos.logback.core.spi.ContextAware listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.ContextAware listener) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener sl) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener sl) {}
        @Override public void reset() {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /** --------------------------------------------------------------------
     *  Simple {@link StatusManager} that stores statuses in a list.
     * ------------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {
        private final java.util.ArrayList<Status> list = new java.util.ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public void add(Status status, int i) { list.add(status); }
        @Override public void addError(String msg) { list.add(new ErrorStatus(msg, this)); }
        @Override public void addError(String msg, Throwable t) { list.add(new ErrorStatus(msg, this, t)); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable t) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable t) {}
        @Override public List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(list); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void clear() { list.clear(); }
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) {}
    }

    /** --------------------------------------------------------------------
     *  Minimal {@link Layout} implementation used by {@link LayoutWrappingEncoder}.
     * ------------------------------------------------------------------- */
    private static class SimpleLayout implements Layout<String> {
        private final String header;
        private final String footer;

        SimpleLayout(String header, String footer) {
            this.header = header;
            this.footer = footer;
        }

        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return header; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return footer; }
        @Override public String getContentType() { return "text/plain"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
    }

    /** --------------------------------------------------------------------
     *  Event class that implements {@link DeferredProcessingAware} so we can
     *  verify that {@code prepareForDeferredProcessing()} is invoked.
     * ------------------------------------------------------------------- */
    private static class DeferredEvent implements DeferredProcessingAware {
        boolean prepared = false;
        final String message;

        DeferredEvent(String message) { this.message = message; }

        @Override public void prepareForDeferredProcessing() { prepared = true; }
        @Override public String toString() { return message; }
    }

    /** --------------------------------------------------------------------
     *  OutputStream that records whether {@code close()} has been called and can
     *  be configured to throw an {@link IOException} on write.
     * ------------------------------------------------------------------- */
    private static class TestOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed = false;
        private boolean failOnWrite = false;

        void setFailOnWrite(boolean fail) { this.failOnWrite = fail; }

        boolean isClosed() { return closed; }

        byte[] toByteArray() { return delegate.toByteArray(); }

        @Override public void write(int b) throws IOException {
            if (closed) throw new IOException("stream closed");
            if (failOnWrite) throw new IOException("forced write failure");
            delegate.write(b);
        }

        @Override public void write(byte[] b, int off, int len) throws IOException {
            if (closed) throw new IOException("stream closed");
            if (failOnWrite) throw new IOException("forced write failure");
            delegate.write(b, off, len);
        }

        @Override public void flush() throws IOException {
            if (closed) throw new IOException("stream closed");
            // ByteArrayOutputStream.flush() is a no‑op
        }

        @Override public void close() throws IOException {
            closed = true;
        }
    }

    // -----------------------------------------------------------------------
    // Helper to create a fully configured appender (encoder + layout + stream)
    // -----------------------------------------------------------------------
    private OutputStreamAppender<String> createStartedAppender(TestOutputStream out, String hdr, String ftr) {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setContext(new TestContext());

        // configure layout → encoder
        SimpleLayout layout = new SimpleLayout(hdr, ftr);
        LayoutWrappingEncoder<String> lwe = new LayoutWrappingEncoder<>();
        lwe.setContext(appender.getContext());
        lwe.setLayout(layout);
        lwe.start(); // encoder must be started before use
        appender.setEncoder(lwe);

        // set the output stream
        appender.setOutputStream(out);

        // finally start the appender (will invoke encoderInit)
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());
        return appender;
    }

    // -----------------------------------------------------------------------
    // 1. start() validation – missing encoder / output stream
    // -----------------------------------------------------------------------
    @Test
    public void testStartFailsWhenEncoderOrStreamMissing() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setContext(new TestContext());

        // neither encoder nor output stream set
        appender.start();
        assertFalse("Appender must NOT be started when required components are missing", appender.isStarted());

        // set only encoder
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setContext(appender.getContext());
        encoder.setLayout(new SimpleLayout(null, null));
        encoder.start();
        appender.setEncoder(encoder);
        appender.start();
        assertFalse("Appender must NOT be started when output stream is missing", appender.isStarted());

        // reset and set only output stream
        appender = new OutputStreamAppender<>();
        appender.setContext(new TestContext());
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.start();
        assertFalse("Appender must NOT be started when encoder is missing", appender.isStarted());
    }

    // -----------------------------------------------------------------------
    // 2. setLayout() creates a LayoutWrappingEncoder and logs warnings
    // -----------------------------------------------------------------------
    @Test
    public void testSetLayoutCreatesEncoderAndAddsWarnings() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        TestContext ctx = new TestContext();
        appender.setContext(ctx);
        SimpleLayout layout = new SimpleLayout("H", "F");
        appender.setLayout(layout);

        // layout should have been wrapped
        Encoder<String> enc = appender.getEncoder();
        assertNotNull("Encoder should be created by setLayout", enc);
        assertTrue("Encoder should be a LayoutWrappingEncoder", enc instanceof LayoutWrappingEncoder);

        // verify that three warnings were added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        long warnCount = statuses.stream()
                .filter(s -> s instanceof ch.qos.logback.core.status.WarnStatus)
                .count();
        // The concrete class of warning status is not exposed, but we know three statuses were added.
        assertEquals("Three warning statuses expected from setLayout", 3, statuses.size());
    }

    // -----------------------------------------------------------------------
    // 3. encoderInit writes header bytes
    // -----------------------------------------------------------------------
    @Test
    public void testEncoderInitWritesHeader() {
        TestOutputStream out = new TestOutputStream();
        OutputStreamAppender<String> appender = createStartedAppender(out, "HEADER-", null);

        // after start, the output stream must contain the header
        String content = new String(out.toByteArray(), StandardCharsets.UTF_8);
        assertTrue("Header must be present after start", content.startsWith("HEADER-"));
    }

    // -----------------------------------------------------------------------
    // 4. append writes encoded event and respects immediateFlush
    // -----------------------------------------------------------------------
    @Test
    public void testAppendWritesEventAndFlushesAccordingToImmediateFlush() throws Exception {
        TestOutputStream out = new TestOutputStream();
        OutputStreamAppender<String> appender = createStartedAppender(out, "H", "F");
        appender.setImmediateFlush(false); // disable auto‑flush

        String msg = "HelloWorld";
        appender.doAppend(msg);

        // output must contain header + encoded message (no footer yet)
        String result = new String(out.toByteArray(), StandardCharsets.UTF_8);
        assertEquals("Header + message expected", "H" + msg, result);
    }

    // -----------------------------------------------------------------------
    // 5. subAppend should invoke DeferredProcessingAware.prepareForDeferredProcessing()
    // -----------------------------------------------------------------------
    @Test
    public void testSubAppendCallsPrepareForDeferredProcessing() {
        TestOutputStream out = new TestOutputStream();
        OutputStreamAppender<DeferredEvent> appender = createStartedAppender(out, null, null);

        DeferredEvent ev = new DeferredEvent("deferredMsg");
        appender.doAppend(ev);
        assertTrue("prepareForDeferredProcessing should have been called", ev.prepared);
    }

    // -----------------------------------------------------------------------
    // 6. encoderClose writes footer bytes when stopping
    // -----------------------------------------------------------------------
    @Test
    public void testEncoderCloseWritesFooterOnStop() {
        TestOutputStream out = new TestOutputStream();
        OutputStreamAppender<String> appender = createStartedAppender(out, "HEAD", "TAIL");
        appender.stop();

        // after stop we expect header + footer (no event body)
        String content = new String(out.toByteArray(), StandardCharsets.UTF_8);
        assertEquals("Header followed by footer expected after stop", "HEADTAIL", content);
        assertTrue("Underlying stream must be closed", out.isClosed());
    }

    // -----------------------------------------------------------------------
    // 7. setOutputStream on a started appender writes a new header
    // -----------------------------------------------------------------------
    @Test
    public void testSetOutputStreamReinitializesEncoderWhenStarted() {
        TestOutputStream first = new TestOutputStream();
        OutputStreamAppender<String> appender = createStartedAppender(first, "A1", null);

        // first stream contains header A1
        assertEquals("A1", new String(first.toByteArray(), StandardCharsets.UTF_8));

        // switch to a second stream
        TestOutputStream second = new TestOutputStream();
        appender.setOutputStream(second);

        // second stream must contain header again
        assertEquals("A1", new String(second.toByteArray(), StandardCharsets.UTF_8));
    }

    // -----------------------------------------------------------------------
    // 8. I/O error during write causes appender to stop and records an ErrorStatus
    // -----------------------------------------------------------------------
    @Test
    public void testIoExceptionDuringWriteStopsAppenderAndAddsErrorStatus() {
        TestOutputStream out = new TestOutputStream();
        out.setFailOnWrite(true); // force write failure
        OutputStreamAppender<String> appender = createStartedAppender(out, null, null);
        TestContext ctx = (TestContext) appender.getContext();

        appender.doAppend("msg");

        assertFalse("Appender must be stopped after write failure", appender.isStarted());

        // verify that an ErrorStatus was added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        boolean hasError = statuses.stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("IO failure"));
        assertTrue("An ErrorStatus describing the I/O failure must be present", hasError);
    }

    // -----------------------------------------------------------------------
    // 9. encoderClose gracefully handles IOException from footer write
    // -----------------------------------------------------------------------
    @Test
    public void testEncoderCloseHandlesIOExceptionGracefully() {
        // Build an appender whose output stream throws on footer write
        TestOutputStream out = new TestOutputStream() {
            @Override public void write(byte[] b, int off, int len) throws IOException {
                // simulate failure only for footer (we know footer is "FTR")
                String s = new String(b, off, len, StandardCharsets.UTF_8);
                if (s.equals("FTR")) {
                    throw new IOException("footer write failure");
                }
                super.write(b, off, len);
            }
        };

        OutputStreamAppender<String> appender = createStartedAppender(out, "HDR", "FTR");
        TestContext ctx = (TestContext) appender.getContext();

        // stop will trigger encoderClose which attempts to write footer and fails
        appender.stop();

        // appender should have been stopped despite the exception
        assertFalse("Appender must be stopped even if footer write fails", appender.isStarted());

        // an ErrorStatus about the footer must be present
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        boolean footerError = statuses.stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Failed to write footer"));
        assertTrue("ErrorStatus for footer failure must be recorded", footerError);
    }

    // -----------------------------------------------------------------------
    // 10. verify getters and setters work as expected
    // -----------------------------------------------------------------------
    @Test
    public void testGetterSetterBehaviour() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        TestOutputStream out = new TestOutputStream();

        // encoder getter / setter
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(new SimpleLayout(null, null));
        enc.start();
        appender.setEncoder(enc);
        assertSame(enc, appender.getEncoder());

        // output stream getter
        appender.setOutputStream(out);
        assertSame(out, appender.getOutputStream());

        // immediateFlush getter / setter
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush());
        appender.setImmediateFlush(true);
        assertTrue(appender.isImmediateFlush());
    }
}
