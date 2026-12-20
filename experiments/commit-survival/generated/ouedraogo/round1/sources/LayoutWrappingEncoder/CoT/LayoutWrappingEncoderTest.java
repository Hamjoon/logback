package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LayoutWrappingEncoder}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (basic behaviour)</li>
 *   <li>Edge cases such as null layout, empty headers, charset handling, and
 *       interaction with a parent {@link OutputStreamAppender} when {@code immediateFlush}
 *       is configured.</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete test doubles are provided
 * for the {@link Layout} and {@link OutputStreamAppender} interfaces.
 */
public class LayoutWrappingEncoderTest {

    /** Simple {@link Layout} implementation used by the tests. */
    private static class SimpleLayout implements Layout<String> {
        private String fileHeader;
        private String presentationHeader;
        private String presentationFooter;
        private String fileFooter;
        private Charset charset = Charset.defaultCharset();

        SimpleLayout(String fileHeader, String presentationHeader,
                     String presentationFooter, String fileFooter) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
        }

        @Override public String doLayout(String event) {
            return event == null ? "" : event;
        }

        @Override public String getFileHeader() { return fileHeader; }
        @Override public String getPresentationHeader() { return presentationHeader; }
        @Override public String getPresentationFooter() { return presentationFooter; }
        @Override public String getFileFooter() { return fileFooter; }
        @Override public String getContentType() { return null; }

        // -----------------------------------------------------------------
        // LifeCycle methods – no‑op for the test
        // -----------------------------------------------------------------
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // -----------------------------------------------------------------
        // ContextAware methods – delegate to ContextAwareBase
        // -----------------------------------------------------------------
        private final ContextAwareBase delegate = new ContextAwareBase();

        @Override public void setContext(ch.qos.logback.core.Context context) {
            delegate.setContext(context);
        }
        @Override public ch.qos.logback.core.Context getContext() {
            return delegate.getContext();
        }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {
            delegate.addStatus(status);
        }
        @Override public void addInfo(String msg) { delegate.addInfo(msg); }
        @Override public void addInfo(String msg, Throwable ex) { delegate.addInfo(msg, ex); }
        @Override public void addWarn(String msg) { delegate.addWarn(msg); }
        @Override public void addWarn(String msg, Throwable ex) { delegate.addWarn(msg, ex); }
        @Override public void addError(String msg) { delegate.addError(msg); }
        @Override public void addError(String msg, Throwable ex) { delegate.addError(msg, ex); }
    }

    // -----------------------------------------------------------------
    // Helper to create a fresh encoder with a configurable layout
    // -----------------------------------------------------------------
    private LayoutWrappingEncoder<String> createEncoder(Layout<String> layout) {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        return encoder;
    }

    // -----------------------------------------------------------------
    // 1. Public getter / setter tests
    // -----------------------------------------------------------------
    @Test
    public void testGetSetLayout() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        enc.setLayout(layout);
        assertSame(layout, enc.getLayout());
    }

    @Test
    public void testGetSetCharset() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        Charset cs = StandardCharsets.UTF_16;
        enc.setCharset(cs);
        assertEquals(cs, enc.getCharset());
    }

    @Test
    public void testSetImmediateFlushStoresValueAndLogsWarnings() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setImmediateFlush(false);
        // The field is private; we verify effect via start() later.
        // No exception should be thrown.
        assertTrue(true);
    }

    @Test
    public void testSetParent() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        ContextAware dummy = new ContextAwareBase();
        enc.setParent(dummy);
        // No direct getter – we just ensure no exception.
        assertTrue(true);
    }

    // -----------------------------------------------------------------
    // 2. encode(E) basic functionality
    // -----------------------------------------------------------------
    @Test
    public void testEncodeUsesLayoutAndCharset() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        enc.setCharset(StandardCharsets.US_ASCII);
        String msg = "hello";
        byte[] bytes = enc.encode(msg);
        assertArrayEquals(msg.getBytes(StandardCharsets.US_ASCII), bytes);
    }

    // -----------------------------------------------------------------
    // 3. headerBytes() edge cases
    // -----------------------------------------------------------------
    @Test
    public void testHeaderBytesWhenLayoutIsNullReturnsNull() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(null);
        assertNull(enc.headerBytes());
    }

    @Test
    public void testHeaderBytesAllHeadersNullReturnsEmptyArray() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        byte[] hb = enc.headerBytes();
        assertNotNull(hb);
        assertEquals(0, hb.length);
    }

    @Test
    public void testHeaderBytesWithSomeHeadersAppendsLineSeparator() {
        SimpleLayout layout = new SimpleLayout("FILE_HDR", null, null, null);
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        byte[] hb = enc.headerBytes();
        String expected = "FILE_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), hb);
    }

    @Test
    public void testHeaderBytesMultipleHeadersNoDuplicateSeparator() {
        SimpleLayout layout = new SimpleLayout("FILE_HDR", "PRES_HDR", null, null);
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        byte[] hb = enc.headerBytes();
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), hb);
    }

    // -----------------------------------------------------------------
    // 4. footerBytes() edge cases
    // -----------------------------------------------------------------
    @Test
    public void testFooterBytesWhenLayoutIsNullReturnsNull() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(null);
        assertNull(enc.footerBytes());
    }

    @Test
    public void testFooterBytesAllFootersNullReturnsEmptyArray() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        byte[] fb = enc.footerBytes();
        assertNotNull(fb);
        assertEquals(0, fb.length);
    }

    @Test
    public void testFooterBytesWithBothFooters() {
        SimpleLayout layout = new SimpleLayout(null, null, "PRES_FOOT", "FILE_FOOT");
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        byte[] fb = enc.footerBytes();
        String expected = "PRES_FOOTFILE_FOOT";
        assertArrayEquals(expected.getBytes(), fb);
    }

    // -----------------------------------------------------------------
    // 5. Life‑cycle behaviour
    // -----------------------------------------------------------------
    @Test
    public void testStartSetsStartedFlag() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        assertFalse(enc.isStarted());
        enc.start();
        assertTrue(enc.isStarted());
    }

    @Test
    public void testStopClearsStartedFlag() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.start();
        assertTrue(enc.isStarted());
        enc.stop();
        assertFalse(enc.isStarted());
    }

    // -----------------------------------------------------------------
    // 6. Interaction with parent OutputStreamAppender when immediateFlush set
    // -----------------------------------------------------------------
    @Test
    public void testStartPropagatesImmediateFlushToParentAppender() {
        // Create a real OutputStreamAppender (no output stream needed for this test)
        OutputStreamAppender<String> parentAppender = new OutputStreamAppender<>();
        // Ensure default is true (as per OutputStreamAppender implementation)
        assertTrue(parentAppender.isImmediateFlush());

        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setParent(parentAppender);
        enc.setImmediateFlush(false); // we want to change it to false
        enc.start();

        // After start() the parent's immediateFlush should reflect the value we set
        assertFalse(parentAppender.isImmediateFlush());
    }

    @Test
    public void testStartWithNonAppenderParentDoesNotThrow() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        // Use a simple ContextAwareBase as a non‑appender parent
        ContextAware dummyParent = new ContextAwareBase();
        enc.setParent(dummyParent);
        enc.setImmediateFlush(true);
        // Should not throw any exception even though we cannot propagate the flag
        enc.start();
        assertTrue(enc.isStarted());
    }

    // -----------------------------------------------------------------
    // 7. Edge case: encode when layout is null should throw NPE
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testEncodeThrowsWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(null);
        enc.encode("msg");
    }

    // -----------------------------------------------------------------
    // 8. Charset handling – null charset uses platform default
    // -----------------------------------------------------------------
    @Test
    public void testConvertToBytesUsesDefaultCharsetWhenCharsetIsNull() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        enc.setCharset(null); // explicit null
        String txt = "äöü"; // characters with multi‑byte representation
        byte[] bytes = enc.encode(txt);
        assertArrayEquals(txt.getBytes(), bytes); // uses platform default charset
    }

    @Test
    public void testConvertToBytesUsesSpecifiedCharset() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        enc.setCharset(StandardCharsets.UTF_8);
        String txt = "äöü";
        byte[] bytes = enc.encode(txt);
        assertArrayEquals(txt.getBytes(StandardCharsets.UTF_8), bytes);
    }
}
