package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class LayoutWrappingEncoderTest {

    /**
     * Minimal concrete {@link Layout} implementation used for the tests.
     * It allows us to control the values returned by the header/footer methods
     * and by {@link #doLayout(Object)}.
     */
    private static class SimpleLayout implements Layout<String> {
        private final String fileHeader;
        private final String presentationHeader;
        private final String presentationFooter;
        private final String fileFooter;
        private boolean started = false;

        SimpleLayout(String fileHeader, String presentationHeader,
                     String presentationFooter, String fileFooter) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
        }

        @Override
        public String doLayout(String event) {
            // simply return the event string unchanged
            return event;
        }

        @Override
        public String getFileHeader() {
            return fileHeader;
        }

        @Override
        public String getPresentationHeader() {
            return presentationHeader;
        }

        @Override
        public String getPresentationFooter() {
            return presentationFooter;
        }

        @Override
        public String getFileFooter() {
            return fileFooter;
        }

        @Override
        public String getContentType() {
            return null;
        }

        // -----------------------------------------------------------------
        // LifeCycle methods (no real work needed for the tests)
        // -----------------------------------------------------------------
        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        // -----------------------------------------------------------------
        // ContextAware methods – simple no‑op implementations
        // -----------------------------------------------------------------
        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }
    }

    /**
     * Simple {@link ContextAware} implementation that records messages
     * added via {@link #addError(String)} and {@link #addWarn(String)}.
     * Used to verify that warnings are emitted when {@code setImmediateFlush}
     * is called.
     */
    private static class DummyContextAware implements ContextAware {
        final List<String> warnings = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        @Override
        public void setContext(ch.qos.logback.core.Context context) { }

        @Override
        public ch.qos.logback.core.Context getContext() { return null; }

        @Override
        public void addStatus(Status status) { }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warnings.add(msg);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg);
        }
    }

    // -----------------------------------------------------------------
    // 1. headerBytes() – various header combinations and charset handling
    // -----------------------------------------------------------------
    @Test
    public void testHeaderBytesWithBothHeadersAndCharset() {
        SimpleLayout layout = new SimpleLayout("FILE_HDR", "PRES_HDR", null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        // Use a charset that encodes non‑ASCII characters differently
        Charset utf8 = Charset.forName("UTF-8");
        encoder.setCharset(utf8);

        byte[] headerBytes = encoder.headerBytes();
        assertNotNull(headerBytes);
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(utf8), headerBytes);
    }

    @Test
    public void testHeaderBytesWithSingleHeaderNoCharset() {
        SimpleLayout layout = new SimpleLayout(null, "ONLY_PRES", null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        // charset left null → platform default charset (use getBytes() without charset)
        byte[] headerBytes = encoder.headerBytes();
        assertNotNull(headerBytes);
        String expected = "ONLY_PRES" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), headerBytes);
    }

    @Test
    public void testHeaderBytesWhenNoHeaders() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        byte[] headerBytes = encoder.headerBytes();
        // No header strings → empty byte array (length 0)
        assertNotNull(headerBytes);
        assertEquals(0, headerBytes.length);
    }

    @Test
    public void testHeaderBytesWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull(encoder.headerBytes());
    }

    // -----------------------------------------------------------------
    // 2. footerBytes() – both footers present, one footers, none, and layout null
    // -----------------------------------------------------------------
    @Test
    public void testFooterBytesWithBothFooters() {
        SimpleLayout layout = new SimpleLayout(null, null, "PRES_FOOT", "FILE_FOOT");
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        byte[] footerBytes = encoder.footerBytes();
        String expected = "PRES_FOOTFILE_FOOT";
        assertArrayEquals(expected.getBytes(), footerBytes);
    }

    @Test
    public void testFooterBytesWithNoFooters() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        byte[] footerBytes = encoder.footerBytes();
        assertEquals(0, footerBytes.length);
    }

    @Test
    public void testFooterBytesWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull(encoder.footerBytes());
    }

    // -----------------------------------------------------------------
    // 3. encode() – ensure conversion respects charset
    // -----------------------------------------------------------------
    @Test
    public void testEncodeRespectsCharset() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        Charset iso = Charset.forName("ISO-8859-1");
        encoder.setCharset(iso);

        String event = "café"; // contains a non‑ASCII character
        byte[] encoded = encoder.encode(event);
        assertArrayEquals(event.getBytes(iso), encoded);
    }

    @Test
    public void testEncodeUsesDefaultCharsetWhenNoneSet() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        // No charset set → default platform charset
        String event = "plain";
        byte[] encoded = encoder.encode(event);
        assertArrayEquals(event.getBytes(), encoded);
    }

    // -----------------------------------------------------------------
    // 4. LifeCycle – start(), stop(), isStarted()
    // -----------------------------------------------------------------
    @Test
    public void testStartStopIsStarted() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        assertFalse(encoder.isStarted());

        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse(encoder.isStarted());
    }

    // -----------------------------------------------------------------
    // 5. ImmediateFlush handling – propagation to parent OutputStreamAppender
    // -----------------------------------------------------------------
    @Test
    public void testImmediateFlushIsPropagatedToParentAppender() {
        // Create a real OutputStreamAppender (no actual output stream needed for this test)
        OutputStreamAppender<String> parentAppender = new OutputStreamAppender<>();
        // By default OutputStreamAppender's immediateFlush is true; we set it to false to detect change
        parentAppender.setImmediateFlush(false);

        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setParent(parentAppender);
        encoder.setImmediateFlush(true); // request true

        // start() should propagate the value to the parent
        encoder.start();
        assertTrue(parentAppender.isImmediateFlush());
        assertTrue(encoder.isStarted());
    }

    @Test
    public void testImmediateFlushWhenParentIsNotAppenderAddsError() {
        DummyContextAware dummyParent = new DummyContextAware();

        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setParent(dummyParent);
        encoder.setImmediateFlush(false); // any value

        encoder.start();

        // Since the parent is not an OutputStreamAppender, an error should be recorded
        assertEquals(1, dummyParent.errors.size());
        assertTrue(dummyParent.errors.get(0).contains("Could not set the \"immediateFlush\""));
    }

    // -----------------------------------------------------------------
    // 6. Warnings emitted when setImmediateFlush is called (basic verification)
    // -----------------------------------------------------------------
    @Test
    public void testSetImmediateFlushEmitsWarnings() {
        DummyContextAware dummyParent = new DummyContextAware();

        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setParent(dummyParent);
        encoder.setImmediateFlush(true);

        // Two warnings are added according to the implementation
        assertEquals(2, dummyParent.warnings.size());
        assertTrue(dummyParent.warnings.get(0).contains("As of version 1.2.0"));
        assertTrue(dummyParent.warnings.get(1).contains("Please move \"immediateFlush\""));
    }
}
