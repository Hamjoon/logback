package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class LayoutWrappingEncoderTest {

    /** --------------------------------------------------------------------
     *  Helper classes used by the tests
     *  ----------------------------------------------------------------- */

    /** Simple implementation of {@link Layout} that returns configurable
     *  header/footer strings and simply echoes the event passed to {@code doLayout}. */
    private static class SimpleStringLayout implements Layout<String> {

        private final String fileHeader;
        private final String presentationHeader;
        private final String presentationFooter;
        private final String fileFooter;

        SimpleStringLayout(String fileHeader, String presentationHeader,
                           String presentationFooter, String fileFooter) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
        }

        @Override public String doLayout(String event) { return event; }

        @Override public String getFileHeader() { return fileHeader; }

        @Override public String getPresentationHeader() { return presentationHeader; }

        @Override public String getPresentationFooter() { return presentationFooter; }

        @Override public String getFileFooter() { return fileFooter; }

        @Override public String getContentType() { return null; }

        /* --------- LifeCycle methods (no‑op for the test) --------- */
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }

        /* --------- ContextAware methods (no‑op for the test) --------- */
        @Override public void setContext(Context context) { }
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
    }

    /** Minimal {@link OutputStreamAppender} that exposes the *immediateFlush*
     *  flag so the test can verify that {@code LayoutWrappingEncoder} propagates
     *  the setting correctly. */
    private static class TestOutputStreamAppender<E> extends OutputStreamAppender<E> {

        private Boolean immediateFlushValue = null;

        @Override
        public void setImmediateFlush(boolean immediateFlush) {
            this.immediateFlushValue = immediateFlush;
            super.setImmediateFlush(immediateFlush);
        }

        public Boolean getImmediateFlushValue() {
            return immediateFlushValue;
        }

        /* The abstract methods from UnsynchronizedAppenderBase are irrelevant for the
         * test – we provide empty implementations. */
        @Override protected void append(E eventObject) { }
        @Override protected void closeOutputStream() { }
        @Override protected void subAppend(E event) { }
        @Override protected void writeOut(E event) { }
    }

    /** Simple {@link ContextAware} implementation used when we need a parent that is
     *  *not* an {@link OutputStreamAppender}. */
    private static class DummyContextAware implements ContextAware {
        @Override public void setContext(Context context) { }
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
    }

    /** --------------------------------------------------------------------
     *  1. headerBytes() – null layout
     *  ----------------------------------------------------------------- */
    @Test
    public void headerBytes_returnsNullWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull("headerBytes should be null when layout is null", encoder.headerBytes());
    }

    /** --------------------------------------------------------------------
     *  2. headerBytes() – both headers present → line separator appended
     *  ----------------------------------------------------------------- */
    @Test
    public void headerBytes_includesLineSeparatorWhenBothHeadersPresent() {
        SimpleStringLayout layout = new SimpleStringLayout(
                "FILE_HDR", "PRES_HDR", null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] bytes = encoder.headerBytes();
        assertNotNull(bytes);
        String result = new String(bytes);
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, result);
    }

    /** --------------------------------------------------------------------
     *  3. headerBytes() – only file header → no line separator
     *  ----------------------------------------------------------------- */
    @Test
    public void headerBytes_withoutPresentationHeaderDoesNotAddSeparator() {
        SimpleStringLayout layout = new SimpleStringLayout(
                "ONLY_FILE_HDR", null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] bytes = encoder.headerBytes();
        assertNotNull(bytes);
        String result = new String(bytes);
        assertEquals("ONLY_FILE_HDR", result);
    }

    /** --------------------------------------------------------------------
     *  4. headerBytes() – both headers null → empty byte array (length 0)
     *  ----------------------------------------------------------------- */
    @Test
    public void headerBytes_withNoHeadersReturnsEmptyArray() {
        SimpleStringLayout layout = new SimpleStringLayout(
                null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] bytes = encoder.headerBytes();
        assertNotNull(bytes);
        assertEquals(0, bytes.length);
    }

    /** --------------------------------------------------------------------
     *  5. footerBytes() – ordering and concatenation
     *  ----------------------------------------------------------------- */
    @Test
    public void footerBytes_combinesPresentationAndFileFooterInCorrectOrder() {
        SimpleStringLayout layout = new SimpleStringLayout(
                null, null, "PRES_FOOTER", "FILE_FOOTER");
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] bytes = encoder.footerBytes();
        assertNotNull(bytes);
        String result = new String(bytes);
        assertEquals("PRES_FOOTERFILE_FOOTER", result);
    }

    /** --------------------------------------------------------------------
     *  6. encode() – respects charset when set
     *  ----------------------------------------------------------------- */
    @Test
    public void encode_usesSpecifiedCharset() {
        SimpleStringLayout layout = new SimpleStringLayout(
                null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        encoder.setCharset(Charset.forName("UTF-8"));

        String event = "ä"; // U+00E4, two bytes in UTF‑8
        byte[] result = encoder.encode(event);
        assertEquals(2, result.length);
        assertArrayEquals(event.getBytes(Charset.forName("UTF-8")), result);
    }

    /** --------------------------------------------------------------------
     *  7. encode() – default charset (null) falls back to platform default
     *  ----------------------------------------------------------------- */
    @Test
    public void encode_usesDefaultCharsetWhenNoneIsSet() {
        SimpleStringLayout layout = new SimpleStringLayout(
                null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        // charset stays null

        String event = "test";
        byte[] result = encoder.encode(event);
        assertArrayEquals(event.getBytes(), result);
    }

    /** --------------------------------------------------------------------
     *  8. Life‑cycle start/stop/isStarted()
     *  ----------------------------------------------------------------- */
    @Test
    public void lifeCycleMethodsToggleStartedFlag() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        assertFalse("Encoder should be stopped initially", encoder.isStarted());

        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());
    }

    /** --------------------------------------------------------------------
     *  9. ImmediateFlush propagation to an OutputStreamAppender parent
     *  ----------------------------------------------------------------- */
    @Test
    public void setImmediateFlush_propagatesToOutputStreamAppenderParentOnStart() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setImmediateFlush(true);

        TestOutputStreamAppender<String> appender = new TestOutputStreamAppender<>();
        encoder.setParent(appender);

        encoder.start(); // should invoke appender.setImmediateFlush(true)

        assertEquals("ImmediateFlush flag must be propagated to parent appender",
                Boolean.TRUE, appender.getImmediateFlushValue());
    }

    /** --------------------------------------------------------------------
     *  10. ImmediateFlush set with a non‑appender parent does not throw
     *  ----------------------------------------------------------------- */
    @Test
    public void setImmediateFlush_withNonAppenderParentDoesNotFail() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setImmediateFlush(false);
        encoder.setParent(new DummyContextAware());

        // No exception should be thrown; we simply invoke start()
        encoder.start();
        assertTrue("Encoder should still be started", encoder.isStarted());
    }
}
