package ch.qos.logback.core;
import ch.qos.logback.core.LayoutBase;


import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.layout.LayoutBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class OutputStreamAppenderTest {

    /**
     * Simple Encoder implementation that returns deterministic header/footer/encoded bytes.
     */
    private static class SimpleStringEncoder implements Encoder<String> {
        private boolean started = false;

        @Override public byte[] headerBytes() { return "HEADER".getBytes(StandardCharsets.UTF_8); }
        @Override public byte[] footerBytes() { return "FOOTER".getBytes(StandardCharsets.UTF_8); }
        @Override public byte[] encode(String event) { return event.getBytes(StandardCharsets.UTF_8); }

        // ----- LifeCycle -------------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // ----- ContextAware -----------------------------------------------------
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

    /**
     * Simple Layout that just returns the event's toString().
     */
    private static class SimpleStringLayout extends LayoutBase<String> {
        @Override public String doLayout(String event) { return event; }
    }

    /**
     * Event that implements DeferredProcessingAware so we can verify that the method is
     * invoked by {@link OutputStreamAppender#subAppend(Object)}.
     */
    private static class DeferredString implements DeferredProcessingAware {
        final String payload;
        boolean prepared = false;

        DeferredString(String payload) { this.payload = payload; }

        @Override public void prepareForDeferredProcessing() { prepared = true; }

        @Override public String toString() { return payload; }
    }

    /**
     * OutputStream that records whether {@code close()} was invoked.
     */
    private static class CloseTrackingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        boolean closed = false;

        @Override public void write(int b) throws IOException { delegate.write(b); }
        @Override public void write(byte[] b, int off, int len) throws IOException { delegate.write(b, off, len); }
        @Override public void flush() throws IOException { delegate.flush(); }
        @Override public void close() throws IOException { closed = true; super.close(); }

        byte[] toByteArray() { return delegate.toByteArray(); }
    }

    /**
     * Subclass exposing the protected members of {@link OutputStreamAppender}
     * that we need to test.
     */
    private static class TestableAppender extends OutputStreamAppender<String> {
        void exposeWriteBytes(byte[] bytes) throws IOException { super.writeBytes(bytes); }
        void exposeWriteOut(String event) throws IOException { super.writeOut(event); }
        void exposeSubAppend(String event) { super.subAppend(event); }
        void exposeEncoderInit() { super.encoderInit(); }
        void exposeEncoderClose() { super.encoderClose(); }
        void exposeCloseOutputStream() { super.closeOutputStream(); }
        void exposeWriteByteArrayToOutputStreamWithPossibleFlush(byte[] bytes) throws IOException {
            super.writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    /*** 1. start() – happy path **********************************************/
    @Test
    public void testStartWithValidEncoderAndOutputStream() {
        TestableAppender appender = new TestableAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        appender.setEncoder(encoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // header must have been written during start()
        assertArrayEquals("HEADER".getBytes(StandardCharsets.UTF_8), baos.toByteArray());
    }

    /*** 2. start() – missing encoder *****************************************/
    @Test
    public void testStartFailsWhenEncoderMissing() {
        TestableAppender appender = new TestableAppender();
        appender.setOutputStream(new ByteArrayOutputStream()); // stream present, encoder null

        appender.start();

        assertFalse("Appender must NOT be started when encoder is missing", appender.isStarted());
    }

    /*** 3. setLayout() creates a LayoutWrappingEncoder **********************/
    @Test
    public void testSetLayoutCreatesLayoutWrappingEncoder() {
        TestableAppender appender = new TestableAppender();
        SimpleStringLayout layout = new SimpleStringLayout();

        appender.setLayout(layout);

        Encoder<String> enc = appender.getEncoder();
        assertNotNull("Encoder should be set by setLayout", enc);
        assertTrue("Encoder must be a LayoutWrappingEncoder", enc instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<String> lwe = (LayoutWrappingEncoder<String>) enc;
        assertSame("The layout inside the encoder must be the one we supplied", layout, lwe.getLayout());
    }

    /*** 4. writeByteArrayToOutputStreamWithPossibleFlush respects immediateFlush */
    @Test
    public void testWriteByteArrayFlushBehavior() throws IOException {
        TestableAppender appender = new TestableAppender();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.setImmediateFlush(true);
        appender.start();

        byte[] data = "XYZ".getBytes(StandardCharsets.UTF_8);
        appender.exposeWriteByteArrayToOutputStreamWithPossibleFlush(data);

        assertArrayEquals("Written bytes must match", data, baos.toByteArray());
        // ByteArrayOutputStream.flush() is a no‑op, so we just verify no exception.
    }

    /*** 5. subAppend() processes DeferredProcessingAware **********************/
    @Test
    public void testSubAppendDeferredProcessing() throws IOException {
        TestableAppender appender = new TestableAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        appender.setEncoder(encoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();

        DeferredString event = new DeferredString("deferred");
        appender.exposeSubAppend(event.payload); // subAppend works on String, we pass payload

        // Because the event we passed is a plain String, the DeferredProcessingAware path is not exercised.
        // To test the path we need to call subAppend directly with a DeferredString.
        // We'll invoke the protected method via reflection.
        try {
            java.lang.reflect.Method m = OutputStreamAppender.class.getDeclaredMethod("subAppend", Object.class);
            m.setAccessible(true);
            m.invoke(appender, event);
        } catch (Exception e) {
            fail("Reflection call to subAppend failed: " + e);
        }

        assertTrue("prepareForDeferredProcessing should have been called", event.prepared);
        assertArrayEquals("Encoded event should be written", "deferred".getBytes(StandardCharsets.UTF_8), baos.toByteArray());
    }

    /*** 6. subAppend() handles IOException from encoder **********************/
    @Test
    public void testSubAppendHandlesIOException() {
        TestableAppender appender = new TestableAppender();

        // Encoder that throws IOException on encode()
        Encoder<String> badEncoder = new Encoder<String>() {
            @Override public byte[] headerBytes() { return new byte[0]; }
            @Override public byte[] footerBytes() { return new byte[0]; }
            @Override public byte[] encode(String event) { throw new RuntimeException(new IOException("boom")); }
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
        };

        appender.setEncoder(badEncoder);
        appender.setOutputStream(new ByteArrayOutputStream());
        appender.start();

        // invoke subAppend – it should catch the IOException and set started = false
        appender.exposeSubAppend("any");

        assertFalse("Appender must be stopped after IOException", appender.isStarted());
    }

    /*** 7. stop() closes the underlying stream ******************************/
    @Test
    public void testStopClosesStream() {
        TestableAppender appender = new TestableAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        appender.setEncoder(encoder);
        CloseTrackingOutputStream ctos = new CloseTrackingOutputStream();
        appender.setOutputStream(ctos);
        appender.start();

        appender.stop();

        assertTrue("Underlying OutputStream must be closed after stop()", ctos.closed);
        assertNull("outputStream reference must be cleared after stop()", appender.getOutputStream());
        assertFalse("Appender must report not started after stop()", appender.isStarted());
    }

    /*** 8. encoderClose() writes footer ****************************************/
    @Test
    public void testEncoderCloseWritesFooter() {
        TestableAppender appender = new TestableAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        appender.setEncoder(encoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start(); // writes header

        // directly invoke encoderClose (normally called by closeOutputStream)
        appender.exposeEncoderClose();

        byte[] expected = concat("HEADER".getBytes(StandardCharsets.UTF_8),
                                 "FOOTER".getBytes(StandardCharsets.UTF_8));
        assertArrayEquals("Header + Footer must be present", expected, baos.toByteArray());
    }

    /*** 9. writeBytes ignores null or empty arrays ****************************/
    @Test
    public void testWriteBytesIgnoresNullOrEmpty() throws IOException {
        TestableAppender appender = new TestableAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        appender.setEncoder(encoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();

        // null array
        appender.exposeWriteBytes(null);
        // empty array
        appender.exposeWriteBytes(new byte[0]);

        // only header should be present
        assertArrayEquals("Only header should have been written", "HEADER".getBytes(StandardCharsets.UTF_8), baos.toByteArray());
    }

    /*** 10. encoderInit writes header ******************************************/
    @Test
    public void testEncoderInitWritesHeader() {
        TestableAppender appender = new TestableAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        appender.setEncoder(encoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);

        // call encoderInit directly (start() also does it)
        appender.exposeEncoderInit();

        assertArrayEquals("Header must be written by encoderInit", "HEADER".getBytes(StandardCharsets.UTF_8), baos.toByteArray());
    }

    /*** 11. writeOut uses encoder.encode ****************************************/
    @Test
    public void testWriteOutUsesEncoder() throws IOException {
        TestableAppender appender = new TestableAppender();
        SimpleStringEncoder encoder = new SimpleStringEncoder();
        appender.setEncoder(encoder);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        appender.start();

        appender.exposeWriteOut("hello");

        byte[] expected = concat("HEADER".getBytes(StandardCharsets.UTF_8),
                                 "hello".getBytes(StandardCharsets.UTF_8));
        assertArrayEquals("Header + encoded event must be present", expected, baos.toByteArray());
    }

    /*** 12. get/setImmediateFlush **********************************************/
    @Test
    public void testImmediateFlushGetterSetter() {
        TestableAppender appender = new TestableAppender();
        assertTrue("Default immediateFlush should be true", appender.isImmediateFlush());

        appender.setImmediateFlush(false);
        assertFalse("ImmediateFlush must reflect the setter", appender.isImmediateFlush());
    }

    /*** Helper to concatenate two byte arrays ******************************************/
    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }
}
