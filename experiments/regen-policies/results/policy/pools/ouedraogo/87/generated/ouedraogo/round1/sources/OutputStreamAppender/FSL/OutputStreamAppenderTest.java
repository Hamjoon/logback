package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class OutputStreamAppenderTest {

    /** Simple encoder that converts a String event to UTF‑8 bytes and returns
     *  configurable header/footer. */
    private static class StringEncoder extends EncoderBase<String> {
        private final byte[] header;
        private final byte[] footer;

        StringEncoder(String header, String footer) {
            this.header = header != null ? header.getBytes(StandardCharsets.UTF_8) : new byte[0];
            this.footer = footer != null ? footer.getBytes(StandardCharsets.UTF_8) : new byte[0];
        }

        @Override
        public byte[] headerBytes() {
            return header;
        }

        @Override
        public byte[] encode(String event) {
            return event != null ? event.getBytes(StandardCharsets.UTF_8) : new byte[0];
        }

        @Override
        public byte[] footerBytes() {
            return footer;
        }
    }

    /** Simple layout – only needed for the setLayout() test. */
    private static class SimpleLayout implements Layout<String> {
        @Override public String doLayout(String event) { return null; }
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
        @Override public boolean isStarted() { return false; }
    }

    /** Event that implements DeferredProcessingAware – used to verify that the
     *  prepareForDeferredProcessing() method is invoked. */
    private static class DeferredEvent implements DeferredProcessingAware {
        boolean prepared = false;
        @Override public void prepareForDeferredProcessing() {
            prepared = true;
        }
    }

    /** OutputStream that records written bytes, flush calls and close state.
     *  It can be configured to throw an IOException on write for failure tests. */
    private static class RecordingOutputStream extends OutputStream {
        private final StringBuilder data = new StringBuilder();
        private boolean closed = false;
        private int flushCount = 0;
        private boolean failOnWrite = false;

        void setFailOnWrite(boolean fail) { this.failOnWrite = fail; }

        @Override public void write(int b) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced write failure");
            }
            data.append((char) b);
        }

        @Override public void write(byte[] b) throws IOException {
            if (failOnWrite) {
                throw new IOException("forced write failure");
            }
            data.append(new String(b, StandardCharsets.UTF_8));
        }

        @Override public void flush() {
            flushCount++;
        }

        @Override public void close() {
            closed = true;
        }

        String getData() {
            return data.toString();
        }

        boolean isClosed() {
            return closed;
        }

        int getFlushCount() {
            return flushCount;
        }
    }

    /** Subclass that exposes protected methods for test purposes. */
    private static class TestableAppender extends OutputStreamAppender<String> {
        void callWriteOut(String event) throws IOException {
            super.writeOut(event);
        }

        void callEncoderClose() {
            super.encoderClose();
        }

        void callEncoderInit() {
            super.encoderInit();
        }

        void callWriteBytes(byte[] bytes) throws IOException {
            super.writeBytes(bytes);
        }
    }

    @Test
    public void testStartFailsWhenEncoderOrOutputStreamMissing() {
        TestableAppender appender = new TestableAppender();
        appender.setName("test");
        // neither encoder nor outputStream set
        appender.start();
        assertFalse("Appender should not start without encoder and outputStream", appender.isStarted());

        // set only encoder
        appender = new TestableAppender();
        appender.setName("test");
        appender.setEncoder(new StringEncoder(null, null));
        appender.start();
        assertFalse(appender.isStarted());

        // set only outputStream
        appender = new TestableAppender();
        appender.setName("test");
        appender.setOutputStream(new RecordingOutputStream());
        appender.start();
        assertFalse(appender.isStarted());
    }

    @Test
    public void testStartWritesHeaderAndAppendsSuccessfully() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setName("test");
        StringEncoder encoder = new StringEncoder("HDR", "FTR");
        appender.setEncoder(encoder);
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        // header should have been written
        assertEquals("HDR", out.getData());

        // write a normal event
        appender.doAppend("Hello");
        assertEquals("HDRHello", out.getData());

        // stop should write footer and close the stream
        appender.stop();
        assertEquals("HDRHelloFTR", out.getData());
        assertTrue(out.isClosed());
    }

    @Test
    public void testEncoderInitFailureLeavesAppenderStopped() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setName("failInit");
        StringEncoder encoder = new StringEncoder("HEAD", null);
        appender.setEncoder(encoder);
        RecordingOutputStream out = new RecordingOutputStream();
        out.setFailOnWrite(true); // force write failure during header write
        appender.setOutputStream(out);
        appender.start();

        assertFalse("Appender must not be started after header write failure", appender.isStarted());
        // stream should still be closed by the start failure handling path
        assertTrue(out.isClosed());
    }

    @Test
    public void testImmediateFlushBehavior() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setName("flushTest");
        appender.setEncoder(new StringEncoder(null, null));
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.start();

        // default immediateFlush = true
        appender.doAppend("A");
        assertEquals(1, out.getFlushCount());

        // disable immediateFlush
        appender.setImmediateFlush(false);
        appender.doAppend("B");
        assertEquals(1, out.getFlushCount()); // still only the first flush
    }

    @Test
    public void testSetLayoutCreatesLayoutWrappingEncoder() {
        TestableAppender appender = new TestableAppender();
        appender.setName("layoutTest");
        SimpleLayout layout = new SimpleLayout();

        appender.setLayout(layout);

        Encoder<String> enc = appender.getEncoder();
        assertNotNull("Encoder should be set after setLayout", enc);
        assertTrue("Encoder should be a LayoutWrappingEncoder",
                enc instanceof LayoutWrappingEncoder);
    }

    @Test
    public void testStopWritesFooterEvenWhenNoFooter() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setName("footerTest");
        StringEncoder encoder = new StringEncoder(null, "FOOT");
        appender.setEncoder(encoder);
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.start();

        // No events written
        appender.stop();
        assertEquals("FOOT", out.getData());
        assertTrue(out.isClosed());
    }

    @Test
    public void testDeferredProcessingAwareIsInvoked() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setName("deferredTest");
        appender.setEncoder(new StringEncoder(null, null));
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.start();

        DeferredEvent event = new DeferredEvent();
        appender.doAppend(event);
        assertTrue("prepareForDeferredProcessing should have been called", event.prepared);
    }

    @Test
    public void testWriteBytesIgnoresNullOrEmptyArray() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setName("nullWriteTest");
        appender.setEncoder(new StringEncoder(null, null));
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.start();

        // null array
        appender.callWriteBytes(null);
        // empty array
        appender.callWriteBytes(new byte[0]);

        // no data should be written
        assertEquals("", out.getData());
    }

    @Test
    public void testEncoderCloseWritesFooterOnStop() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setName("encoderCloseTest");
        StringEncoder encoder = new StringEncoder(null, "FOOTER");
        appender.setEncoder(encoder);
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.start();

        // Directly invoke encoderClose (as stop() does)
        appender.callEncoderClose();
        assertEquals("FOOTER", out.getData());
    }

    @Test
    public void testWriteOutUsesEncoderCorrectly() throws Exception {
        TestableAppender appender = new TestableAppender();
        appender.setName("writeOutTest");
        StringEncoder encoder = new StringEncoder(null, null);
        appender.setEncoder(encoder);
        RecordingOutputStream out = new RecordingOutputStream();
        appender.setOutputStream(out);
        appender.start();

        appender.callWriteOut("XYZ");
        assertEquals("XYZ", out.getData());
    }
}
