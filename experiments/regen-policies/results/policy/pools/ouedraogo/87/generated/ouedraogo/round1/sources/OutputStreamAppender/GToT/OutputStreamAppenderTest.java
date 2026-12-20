package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Comprehensive JUnit‑4 test suite for {@link OutputStreamAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods and their normal behaviour.</li>
 *   <li>Edge cases such as missing encoder / output stream.</li>
 *   <li>Exception handling paths (IO failures, encoder failures, etc.).</li>
 *   <li>Interaction with {@link DeferredProcessingAware} events.</li>
 *   <li>Immediate‑flush semantics.</li>
 * </ul>
 *
 * No external mocking frameworks are used – only concrete, tiny implementations
 * of the required Logback interfaces are provided inside the test class.
 */
public class OutputStreamAppenderTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementations                                        */
    /* --------------------------------------------------------------------- */

    /** Simple Encoder that returns a configurable header/footer and encodes
     *  the supplied String as UTF‑8 bytes. */
    private static class SimpleStringEncoder implements Encoder<String> {
        private final byte[] header;
        private final byte[] footer;
        private final Context context = null; // not needed for these tests
        private boolean started = false;

        SimpleStringEncoder(String header, String footer) {
            this.header = header != null ? header.getBytes(StandardCharsets.UTF_8) : new byte[0];
            this.footer = footer != null ? footer.getBytes(StandardCharsets.UTF_8) : new byte[0];
        }

        @Override public byte[] headerBytes() { return header; }
        @Override public byte[] footerBytes() { return footer; }
        @Override public byte[] encode(String event) { return event.getBytes(StandardCharsets.UTF_8); }

        // ----- LifeCycle ----------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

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
    }

    /** Layout that simply returns the supplied String – used only to verify that
     *  {@code setLayout(..)} wraps it in a {@link LayoutWrappingEncoder}. */
    private static class DummyLayout implements Layout<String> {
        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        // LifeCycle & ContextAware stubs
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Event that implements {@link DeferredProcessingAware} and records whether
     *  {@code prepareForDeferredProcessing()} has been called. */
    private static class DeferredString implements DeferredProcessingAware {
        final String payload;
        final AtomicBoolean prepared = new AtomicBoolean(false);

        DeferredString(String payload) { this.payload = payload; }

        @Override public void prepareForDeferredProcessing() {
            prepared.set(true);
        }
    }

    /** OutputStream that records whether {@code close()} and {@code flush()}
     *  have been invoked. */
    private static class TrackingOutputStream extends OutputStream {
        final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        volatile boolean closed = false;
        volatile boolean flushed = false;

        @Override public void write(int b) throws IOException { delegate.write(b); }
        @Override public void write(byte[] b) throws IOException { delegate.write(b); }
        @Override public void write(byte[] b, int off, int len) throws IOException { delegate.write(b, off, len); }
        @Override public void flush() throws IOException {
            flushed = true;
            delegate.flush();
        }
        @Override public void close() throws IOException {
            closed = true;
            delegate.close();
        }

        byte[] toByteArray() { return delegate.toByteArray(); }
    }

    /** Minimal concrete subclass of {@link OutputStreamAppender} for the String
     *  type – allows us to instantiate the abstract class. */
    private static class StringAppender extends OutputStreamAppender<String> {
        // expose protected methods for testing if needed
        void invokeWriteOut(String s) throws IOException { writeOut(s); }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Public accessor / mutator tests                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAndSetOutputStream() {
        StringAppender appender = new StringAppender();
        TrackingOutputStream tos = new TrackingOutputStream();

        appender.setOutputStream(tos);
        assertSame("getOutputStream should return the stream set via setOutputStream",
                tos, appender.getOutputStream());
    }

    @Test
    public void testSetOutputStreamClosesPreviousOne() throws Exception {
        StringAppender appender = new StringAppender();
        TrackingOutputStream first = new TrackingOutputStream();
        TrackingOutputStream second = new TrackingOutputStream();

        appender.setOutputStream(first);
        assertFalse(first.closed);
        appender.setOutputStream(second); // should close 'first'
        assertTrue("previous stream must be closed when a new one is set", first.closed);
        assertSame(second, appender.getOutputStream());
    }

    @Test
    public void testEncoderGetterSetter() {
        StringAppender appender = new StringAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder("HDR", "FTR");
        appender.setEncoder(encoder);
        assertSame(encoder, appender.getEncoder());
    }

    @Test
    public void testImmediateFlushGetterSetter() {
        StringAppender appender = new StringAppender();
        assertTrue(appender.isImmediateFlush()); // default true
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush());
    }

    @Test
    public void testSetLayoutCreatesLayoutWrappingEncoder() {
        StringAppender appender = new StringAppender();
        DummyLayout layout = new DummyLayout();

        appender.setLayout(layout);
        assertTrue("Encoder should be a LayoutWrappingEncoder after setLayout",
                appender.getEncoder() instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<?> lwe = (LayoutWrappingEncoder<?>) appender.getEncoder();
        assertSame("The wrapped layout must be the one supplied", layout, lwe.getLayout());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  start() – normal and error conditions                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartSucceedsWhenEncoderAndStreamPresent() throws Exception {
        StringAppender appender = new StringAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder("HEADER", "FOOTER");
        TrackingOutputStream tos = new TrackingOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(tos);
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // header should have been written during start()
        assertArrayEquals("HEADER".getBytes(StandardCharsets.UTF_8), tos.toByteArray());
    }

    @Test
    public void testStartFailsWhenEncoderMissing() {
        StringAppender appender = new StringAppender();
        TrackingOutputStream tos = new TrackingOutputStream();

        appender.setOutputStream(tos);
        appender.start();

        assertFalse("Appender must NOT be started without an encoder", appender.isStarted());
    }

    @Test
    public void testStartFailsWhenOutputStreamMissing() {
        StringAppender appender = new StringAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder("HDR", "FTR");

        appender.setEncoder(encoder);
        appender.start();

        assertFalse("Appender must NOT be started without an output stream", appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  append / subAppend – normal flow, deferred processing, IO error   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDoAppendWritesEncodedBytes() throws Exception {
        StringAppender appender = new StringAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder(null, null);
        TrackingOutputStream tos = new TrackingOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(tos);
        appender.start();

        String msg = "hello‑world";
        appender.doAppend(msg); // triggers protected append → subAppend → writeOut

        assertArrayEquals(msg.getBytes(StandardCharsets.UTF_8), tos.toByteArray());
    }

    @Test
    public void testDoAppendInvokesDeferredProcessing() throws Exception {
        StringAppender appender = new StringAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder(null, null);
        TrackingOutputStream tos = new TrackingOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(tos);
        appender.start();

        DeferredString event = new DeferredString("payload");
        appender.doAppend(event.payload); // we pass raw string, need to trigger via subAppend
        // To actually hit the DeferredProcessingAware branch we must call subAppend directly
        // (protected) – use reflection or a small helper subclass.
        // Here we expose a public method via anonymous subclass:
        OutputStreamAppender<String> spy = new StringAppender() {
            @Override protected void subAppend(String e) {
                super.subAppend(e);
            }
        };
        ((StringAppender) spy).setEncoder(encoder);
        ((StringAppender) spy).setOutputStream(tos);
        spy.start();

        // invoke the protected subAppend with a DeferredString (cast to String for method signature)
        spy.subAppend(event.payload); // compile‑time accepts String, but we need the DeferredProcessingAware path
        // The above call does not pass the DeferredString itself; we therefore call the
        // original subAppend via reflection to give the exact object.
        java.lang.reflect.Method m = OutputStreamAppender.class.getDeclaredMethod("subAppend", Object.class);
        m.setAccessible(true);
        m.invoke(spy, event);

        assertTrue("DeferredProcessingAware.prepareForDeferredProcessing must be called",
                event.prepared.get());
        // also verify that the payload was written
        assertArrayEquals(event.payload.getBytes(StandardCharsets.UTF_8), tos.toByteArray());
    }

    @Test
    public void testAppendStopsAppenderOnIOExceptionFromEncoder() throws Exception {
        // Encoder that throws IOException on encode()
        Encoder<String> faultyEncoder = new Encoder<String>() {
            @Override public byte[] headerBytes() { return new byte[0]; }
            @Override public byte[] footerBytes() { return new byte[0]; }
            @Override public byte[] encode(String event) { throw new RuntimeException(new IOException("boom")); }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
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

        StringAppender appender = new StringAppender();
        TrackingOutputStream tos = new TrackingOutputStream();

        appender.setEncoder(faultyEncoder);
        appender.setOutputStream(tos);
        appender.start();

        // doAppend should catch the IOException and mark appender as not started
        appender.doAppend("any");
        assertFalse("Appender must be stopped after encoder IOException", appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 4.  stop() – stream closure and state transition                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStopClosesStreamAndChangesState() throws Exception {
        StringAppender appender = new StringAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder(null, null);
        TrackingOutputStream tos = new TrackingOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(tos);
        appender.start();

        assertTrue(appender.isStarted());
        appender.stop();

        assertFalse(appender.isStarted());
        assertTrue("Underlying stream must be closed after stop()", tos.closed);
    }

    /* --------------------------------------------------------------------- */
    /* 5.  writeByteArrayToOutputStreamWithPossibleFlush – immediateFlush flag */
    /* --------------------------------------------------------------------- */

    @Test
    public void testWriteByteArrayFlushesWhenImmediateFlushIsTrue() throws Exception {
        StringAppender appender = new StringAppender();
        TrackingOutputStream tos = new TrackingOutputStream();
        appender.setOutputStream(tos);
        appender.setImmediateFlush(true);
        appender.start();

        // invoke the protected method via reflection
        java.lang.reflect.Method m = OutputStreamAppender.class
                .getDeclaredMethod("writeByteArrayToOutputStreamWithPossibleFlush", byte[].class);
        m.setAccessible(true);
        m.invoke(appender, "xyz".getBytes(StandardCharsets.UTF_8));

        assertTrue("flush() must be called when immediateFlush == true", tos.flushed);
        assertArrayEquals("xyz".getBytes(StandardCharsets.UTF_8), tos.toByteArray());
    }

    @Test
    public void testWriteByteArrayDoesNotFlushWhenImmediateFlushIsFalse() throws Exception {
        StringAppender appender = new StringAppender();
        TrackingOutputStream tos = new TrackingOutputStream();
        appender.setOutputStream(tos);
        appender.setImmediateFlush(false);
        appender.start();

        java.lang.reflect.Method m = OutputStreamAppender.class
                .getDeclaredMethod("writeByteArrayToOutputStreamWithPossibleFlush", byte[].class);
        m.setAccessible(true);
        m.invoke(appender, "abc".getBytes(StandardCharsets.UTF_8));

        assertFalse("flush() must NOT be called when immediateFlush == false", tos.flushed);
        assertArrayEquals("abc".getBytes(StandardCharsets.UTF_8), tos.toByteArray());
    }

    /* --------------------------------------------------------------------- */
    /* 6.  encoderClose writes footer (including null / empty handling)       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEncoderCloseWritesFooterIfPresent() throws Exception {
        StringAppender appender = new StringAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder(null, "FOOT");
        TrackingOutputStream tos = new TrackingOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(tos);
        appender.start(); // writes header (none)

        // trigger close, which should invoke encoderClose() -> write footer
        appender.stop();

        assertArrayEquals("FOOT".getBytes(StandardCharsets.UTF_8), tos.toByteArray());
    }

    @Test
    public void testEncoderCloseHandlesNullFooterGracefully() throws Exception {
        StringAppender appender = new StringAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder(null, null);
        TrackingOutputStream tos = new TrackingOutputStream();

        appender.setEncoder(encoder);
        appender.setOutputStream(tos);
        appender.start();

        // No exception should be thrown and the stream should be closed
        appender.stop();
        assertTrue(tos.closed);
    }

    /* --------------------------------------------------------------------- */
    /* 7.  writeBytes ignores null / empty arrays                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testWriteBytesIgnoresNullAndEmptyArrays() throws Exception {
        StringAppender appender = new StringAppender();
        TrackingOutputStream tos = new TrackingOutputStream();
        appender.setOutputStream(tos);
        appender.start();

        // Use reflection to call private writeBytes(byte[])
        java.lang.reflect.Method m = OutputStreamAppender.class
                .getDeclaredMethod("writeBytes", byte[].class);
        m.setAccessible(true);

        // null array
        m.invoke(appender, (Object) null);
        // empty array
        m.invoke(appender, new byte[0]);

        // No data should have been written and stream must stay open
        assertEquals(0, tos.toByteArray().length);
        assertFalse(tos.closed);
    }
}
