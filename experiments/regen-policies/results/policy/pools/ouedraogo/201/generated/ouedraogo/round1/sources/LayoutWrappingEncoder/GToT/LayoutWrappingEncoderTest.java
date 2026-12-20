package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class LayoutWrappingEncoderTest {

    /* -------------------------------------------------------------
     * Helper classes
     * ------------------------------------------------------------- */

    /** Simple concrete Layout implementation used by the tests. */
    private static class TestLayout implements Layout<String> {
        private String fileHeader;
        private String presentationHeader;
        private String presentationFooter;
        private String fileFooter;
        private boolean started = false;

        /* setters for test configuration */
        void setFileHeader(String s) { this.fileHeader = s; }
        void setPresentationHeader(String s) { this.presentationHeader = s; }
        void setPresentationFooter(String s) { this.presentationFooter = s; }
        void setFileFooter(String s) { this.fileFooter = s; }

        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return fileHeader; }
        @Override public String getPresentationHeader() { return presentationHeader; }
        @Override public String getPresentationFooter() { return presentationFooter; }
        @Override public String getFileFooter() { return fileFooter; }
        @Override public String getContentType() { return null; }

        /* ContextAware methods – no‑op for the tests */
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        /* LifeCycle methods */
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Encoder subclass that records warnings and errors instead of sending them to a StatusManager. */
    private static class RecordingEncoder<E> extends LayoutWrappingEncoder<E> {
        final List<String> warned = new ArrayList<>();
        final List<String> errored = new ArrayList<>();

        @Override public void addWarn(String msg) {
            warned.add(msg);
        }

        @Override public void addError(String msg) {
            errored.add(msg);
        }
    }

    /** Minimal OutputStreamAppender implementation that records the value passed to setImmediateFlush. */
    private static class TestOutputStreamAppender<E> extends OutputStreamAppender<E> {
        Boolean immediateFlushSet = null;

        @Override public void setImmediateFlush(boolean immediateFlush) {
            this.immediateFlushSet = immediateFlush;
        }

        /* The remaining abstract methods from the hierarchy are no‑ops for the test */
        @Override protected void append(E eventObject) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override protected void closeOutputStream() {}
        @Override protected void writeOut(E event) {}
        @Override protected void updateByteCount(byte[] byteArray) {}
        @Override protected final void writeByteArrayToOutputStreamWithPossibleFlush(byte[] byteArray) {}
        @Override protected void subAppend(E event) {}
    }

    /* -------------------------------------------------------------
     * 1. Public method signatures (extracted for reference)
     * -------------------------------------------------------------
     *
     * public Layout<E> getLayout()
     * public void setLayout(Layout<E> layout)
     * public Charset getCharset()
     * public void setCharset(Charset charset)
     * public void setImmediateFlush(boolean immediateFlush)
     * public byte[] headerBytes()
     * public byte[] footerBytes()
     * public byte[] encode(E event)
     * public boolean isStarted()
     * public void start()
     * public void stop()
     * public void setParent(ContextAware parent)
     */

    /* -------------------------------------------------------------
     * 2. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testGetSetLayout() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout();
        enc.setLayout(layout);
        assertSame(layout, enc.getLayout());
    }

    @Test
    public void testGetSetCharset() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        Charset cs = StandardCharsets.UTF_8;
        enc.setCharset(cs);
        assertEquals(cs, enc.getCharset());
    }

    @Test
    public void testEncodeUsesLayoutAndCharset() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout();
        enc.setLayout(layout);
        enc.setCharset(StandardCharsets.UTF_8);
        String msg = "hello world";
        byte[] expected = msg.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, enc.encode(msg));
    }

    @Test
    public void testEncodeUsesDefaultCharsetWhenNoneSet() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout();
        enc.setLayout(layout);
        String msg = "abc123";
        // default charset – use the platform default for comparison
        byte[] expected = msg.getBytes();
        assertArrayEquals(expected, enc.encode(msg));
    }

    @Test(expected = NullPointerException.class)
    public void testEncodeNullLayoutResultThrowsNPE() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        Layout<String> layout = new Layout<String>() {
            @Override public String doLayout(String event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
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
        };
        enc.setLayout(layout);
        enc.encode("anything"); // should throw NPE because layout returns null
    }

    @Test
    public void testHeaderBytesWithNullLayoutReturnsNull() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        enc.setLayout(null);
        assertNull(enc.headerBytes());
    }

    @Test
    public void testFooterBytesWithNullLayoutReturnsNull() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        enc.setLayout(null);
        assertNull(enc.footerBytes());
    }

    @Test
    public void testHeaderBytesWithBothHeadersPresentAddsLineSeparator() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout();
        layout.setFileHeader("FILE_HDR");
        layout.setPresentationHeader("PRES_HDR");
        enc.setLayout(layout);
        byte[] result = enc.headerBytes();
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testHeaderBytesWithOnlyFileHeaderAddsLineSeparator() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout();
        layout.setFileHeader("ONLY_FILE");
        layout.setPresentationHeader(null);
        enc.setLayout(layout);
        byte[] result = enc.headerBytes();
        String expected = "ONLY_FILE" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testHeaderBytesWithNoHeadersReturnsEmptyArray() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout(); // all headers null
        enc.setLayout(layout);
        byte[] result = enc.headerBytes();
        assertEquals(0, result.length);
    }

    @Test
    public void testFooterBytesConcatenatesFooterAndFileFooterWithoutSeparator() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout();
        layout.setPresentationFooter("PRES_FOOT");
        layout.setFileFooter("FILE_FOOT");
        enc.setLayout(layout);
        byte[] result = enc.footerBytes();
        String expected = "PRES_FOOTFILE_FOOT";
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void testFooterBytesWithOnlyPresentationFooter() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout();
        layout.setPresentationFooter("ONLY_PRES");
        enc.setLayout(layout);
        byte[] result = enc.footerBytes();
        assertArrayEquals("ONLY_PRES".getBytes(), result);
    }

    @Test
    public void testFooterBytesWithNoFootersReturnsEmptyArray() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout();
        enc.setLayout(layout);
        byte[] result = enc.footerBytes();
        assertEquals(0, result.length);
    }

    @Test
    public void testIsStartedBeforeAndAfterStartStop() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        assertFalse(enc.isStarted());
        enc.start();
        assertTrue(enc.isStarted());
        enc.stop();
        assertFalse(enc.isStarted());
    }

    /* -------------------------------------------------------------
     * 3. Edge‑case / exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testSetImmediateFlushLogsTwoWarnings() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        enc.setImmediateFlush(true);
        assertEquals(2, enc.warned.size());
        assertTrue(enc.warned.get(0).contains("immediateFlush"));
        assertTrue(enc.warned.get(1).contains("move \"immediateFlush\""));
    }

    @Test
    public void testStartWithParentBeingOutputStreamAppenderPropagatesImmediateFlush() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestOutputStreamAppender<String> parent = new TestOutputStreamAppender<>();
        enc.setParent(parent);
        enc.setImmediateFlush(false); // this also records the warning messages
        enc.start(); // should forward the value to parent
        assertNotNull(parent.immediateFlushSet);
        assertFalse(parent.immediateFlushSet);
        // also verify that a warning about setting the property was emitted
        assertEquals(2, enc.warned.size()); // from setImmediateFlush
        // start adds an additional warning about setting the property on the appender
        assertTrue(enc.warned.get(2).contains("Setting the \"immediateFlush\" property"));
    }

    @Test
    public void testStartWithNonOutputStreamAppenderAddsError() {
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        // a simple ContextAware implementation that does nothing
        ContextAware dummyParent = new ContextAware() {
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        enc.setParent(dummyParent);
        enc.setImmediateFlush(true);
        enc.start();
        assertEquals(1, enc.errored.size());
        assertTrue(enc.errored.get(0).contains("Could not set the \"immediateFlush\" property"));
    }

    @Test
    public void testConvertToBytesRespectsCharset() throws Exception {
        // This test reaches the private convertToBytes method via public encode()
        RecordingEncoder<String> enc = new RecordingEncoder<>();
        TestLayout layout = new TestLayout();
        enc.setLayout(layout);
        enc.setCharset(StandardCharsets.UTF_16LE);
        String msg = "charset test";
        byte[] expected = msg.getBytes(StandardCharsets.UTF_16LE);
        assertArrayEquals(expected, enc.encode(msg));
    }
}
