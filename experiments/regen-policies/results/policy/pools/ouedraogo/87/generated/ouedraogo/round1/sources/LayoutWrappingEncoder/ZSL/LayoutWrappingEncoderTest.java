package ch.qos.logback.core.encoder;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.Assert.*;

public class LayoutWrappingEncoderTest {

    /**
     * Minimal concrete {@link Layout} implementation used for the tests.
     */
    private static class SimpleLayout implements Layout<String> {
        private final String fileHeader;
        private final String presentationHeader;
        private final String presentationFooter;
        private final String fileFooter;
        private final String contentType;
        private final String layoutResult;

        SimpleLayout(String fileHeader, String presentationHeader,
                     String presentationFooter, String fileFooter,
                     String layoutResult) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
            this.contentType = "text/plain";
            this.layoutResult = layoutResult;
        }

        @Override public String doLayout(String event) {
            return layoutResult != null ? layoutResult.replace("{event}", event) : "";
        }

        @Override public String getFileHeader() {
            return fileHeader;
        }

        @Override public String getPresentationHeader() {
            return presentationHeader;
        }

        @Override public String getPresentationFooter() {
            return presentationFooter;
        }

        @Override public String getFileFooter() {
            return fileFooter;
        }

        @Override public String getContentType() {
            return contentType;
        }

        /* ----- LifeCycle methods (no‑op) ----- */
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        /* ----- ContextAware methods (no‑op) ----- */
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
     * Minimal concrete {@link OutputStreamAppender} that records the value
     * passed to {@link #setImmediateFlush(boolean)}.
     */
    private static class RecordingAppender<E> extends OutputStreamAppender<E> {
        private Boolean immediateFlushValue = null;

        @Override public void setImmediateFlush(boolean immediateFlush) {
            this.immediateFlushValue = immediateFlush;
        }

        public Boolean getRecordedImmediateFlush() {
            return immediateFlushValue;
        }

        /* The following methods are not required for the tests and are
           implemented as no‑ops. */
        @Override protected void append(E eventObject) {}
        @Override public OutputStream getOutputStream() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override protected void closeOutputStream() {}
        @Override protected void writeOut(E event) throws IOException {}
        @Override protected void writeByteArrayToOutputStreamWithPossibleFlush(byte[] byteArray) throws IOException {}
        @Override protected void subAppend(E event) {}
        @Override public Encoder<E> getEncoder() { return null; }
        @Override public void setEncoder(Encoder<E> encoder) {}
    }

    /* -------------------------------------------------
       1. headerBytes() tests
       ------------------------------------------------- */

    @Test
    public void headerBytes_WithFileAndPresentationHeaders_AppendsLineSeparator() {
        SimpleLayout layout = new SimpleLayout("FILE_HDR", "PRES_HDR", null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] result = encoder.headerBytes();
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, new String(result));
    }

    @Test
    public void headerBytes_OnlyPresentationHeader_AppendsLineSeparator() {
        SimpleLayout layout = new SimpleLayout(null, "PRES_HDR", null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] result = encoder.headerBytes();
        String expected = "PRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, new String(result));
    }

    @Test
    public void headerBytes_NoHeaders_ReturnsEmptyArray() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] result = encoder.headerBytes();
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void headerBytes_NullLayout_ReturnsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull(encoder.headerBytes());
    }

    /* -------------------------------------------------
       2. footerBytes() tests
       ------------------------------------------------- */

    @Test
    public void footerBytes_WithBothFooters_ConcatenatesInOrder() {
        SimpleLayout layout = new SimpleLayout(null, null, "PRES_FOOT", "FILE_FOOT", null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] result = encoder.footerBytes();
        String expected = "PRES_FOOTFILE_FOOT";
        assertEquals(expected, new String(result));
    }

    @Test
    public void footerBytes_NoFooters_ReturnsEmptyArray() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        byte[] result = encoder.footerBytes();
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void footerBytes_NullLayout_ReturnsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull(encoder.footerBytes());
    }

    /* -------------------------------------------------
       3. encode() tests
       ------------------------------------------------- */

    @Test
    public void encode_UsesLayoutDoLayoutResult() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null, "event:{event}");
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        byte[] result = encoder.encode("TEST");
        assertEquals("event:TEST", new String(result));
    }

    @Test
    public void encode_WithCharset_UsesSpecifiedCharset() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null, "µñïçø∂é");
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        byte[] result = encoder.encode("ignored");
        assertArrayEquals("µñïçø∂é".getBytes(utf8), result);
    }

    /* -------------------------------------------------
       4. start()/stop() and immediateFlush handling
       ------------------------------------------------- */

    @Test
    public void start_WithImmediateFlushAndAppenderParent_PropagatesToAppender() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        RecordingAppender<String> parent = new RecordingAppender<>();
        encoder.setParent(parent);
        encoder.setImmediateFlush(true); // should generate two warnings
        encoder.start();

        // Verify that the parent appender received the flag
        assertEquals(Boolean.TRUE, parent.getRecordedImmediateFlush());

        // Verify that the encoder is marked as started
        assertTrue(encoder.isStarted());

        // Verify that two warnings were added (setImmediateFlush triggers two warnings)
        List<Status> warnings = encoder.getStatusManager().getCopyOfStatusList();
        long warnCount = warnings.stream()
                .filter(s -> s.getLevel() == Status.WARN)
                .count();
        assertTrue("Expected at least two WARN statuses", warnCount >= 2);
    }

    @Test
    public void start_WithImmediateFlushAndNonAppenderParent_LogsError() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        // Use a simple ContextAwareBase as a dummy parent (not an OutputStreamAppender)
        ContextAware dummyParent = new ContextAwareBase();
        encoder.setParent(dummyParent);
        encoder.setImmediateFlush(false);
        encoder.start();

        // Encoder should still be started
        assertTrue(encoder.isStarted());

        // An error status must have been recorded
        List<Status> errors = encoder.getStatusManager().getCopyOfStatusList();
        boolean hasError = errors.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertTrue("Expected an ERROR status", hasError);
    }

    @Test
    public void setImmediateFlush_AddsTwoWarnings() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setImmediateFlush(false);

        List<Status> warnings = encoder.getStatusManager().getCopyOfStatusList();
        long warnCount = warnings.stream()
                .filter(s -> s.getLevel() == Status.WARN)
                .count();
        assertTrue("Two WARN messages expected", warnCount >= 2);
    }

    @Test
    public void stop_ResetsStartedFlag() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse(encoder.isStarted());
    }
}
