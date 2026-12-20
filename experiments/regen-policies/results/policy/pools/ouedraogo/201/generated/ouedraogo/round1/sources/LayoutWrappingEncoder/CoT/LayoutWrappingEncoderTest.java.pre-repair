package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link LayoutWrappingEncoder}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API visibility and basic behaviour</li>
 *   <li>Correct handling of {@code null} layout</li>
 *   <li>Header/footer concatenation logic</li>
 *   <li>Charset conversion</li>
 *   <li>Lifecycle methods (start/stop/isStarted)</li>
 *   <li>ImmediateFlush handling with a proper parent and with a wrong parent type</li>
 * </ul>
 *
 * No external mocking frameworks are used – simple concrete implementations
 * of {@link Layout} and {@link ContextAware} are provided as inner test classes.
 */
public class LayoutWrappingEncoderTest {

    /** --------------------------------------------------------------------- *
     *  Helper classes
     *  --------------------------------------------------------------------- */

    /**
     * Minimal {@link Layout} implementation for String events.
     */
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

        @Override
        public String doLayout(String event) {
            // simply return the event; null events are allowed for edge‑case testing
            return event;
        }

        @Override public String getFileHeader() { return fileHeader; }
        @Override public String getPresentationHeader() { return presentationHeader; }
        @Override public String getPresentationFooter() { return presentationFooter; }
        @Override public String getFileFooter() { return fileFooter; }
        @Override public String getContentType() { return null; }

        // LifeCycle methods – no‑op for the purpose of the test
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // ContextAware methods – no‑op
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
     * Simple {@link ContextAware} implementation that records the last error
     * and warning messages. Used to verify that {@code LayoutWrappingEncoder}
     * reports configuration problems correctly.
     */
    private static class RecordingContextAware implements ContextAware {

        String lastError;
        String lastWarn;

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}

        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}

        @Override public void addWarn(String msg) { this.lastWarn = msg; }
        @Override public void addWarn(String msg, Throwable ex) { this.lastWarn = msg; }

        @Override public void addError(String msg) { this.lastError = msg; }
        @Override public void addError(String msg, Throwable ex) { this.lastError = msg; }
    }

    /** --------------------------------------------------------------------- *
     *  1.  Public method signatures (extracted for documentation)
     *  --------------------------------------------------------------------- *
     *
     *  public Layout<E> getLayout()
     *  public void setLayout(Layout<E> layout)
     *  public Charset getCharset()
     *  public void setCharset(Charset charset)
     *  public void setImmediateFlush(boolean immediateFlush)
     *  public byte[] headerBytes()
     *  public byte[] footerBytes()
     *  public byte[] encode(E event)
     *  public boolean isStarted()
     *  public void start()
     *  public void stop()
     *  public void setParent(ContextAware parent)
     *
     */

    /** --------------------------------------------------------------------- *
     *  2.  Basic functionality tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testGetterSetterLayout() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        SimpleStringLayout layout = new SimpleStringLayout("fh", "ph", "pf", "ff");
        encoder.setLayout(layout);
        assertSame(layout, encoder.getLayout());
    }

    @Test
    public void testGetterSetterCharset() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        Charset cs = StandardCharsets.UTF_8;
        encoder.setCharset(cs);
        assertEquals(cs, encoder.getCharset());
    }

    @Test
    public void testEncodeUsesLayoutAndCharset() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new SimpleStringLayout(null, null, null, null));
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] bytes = encoder.encode("test");
        assertArrayEquals("test".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testHeaderBytesWithBothHeaders() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new SimpleStringLayout("FILE_HDR", "PRES_HDR", null, null));
        byte[] header = encoder.headerBytes();
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytesWithOnlyOneHeader() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new SimpleStringLayout(null, "PRES_HDR", null, null));
        byte[] header = encoder.headerBytes();
        String expected = "PRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytesWithNoHeaders() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new SimpleStringLayout(null, null, null, null));
        byte[] header = encoder.headerBytes();
        // No header, no line separator – should be empty byte array
        assertArrayEquals(new byte[0], header);
    }

    @Test
    public void testHeaderBytesWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull(encoder.headerBytes());
    }

    @Test
    public void testFooterBytesWithBothFooters() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new SimpleStringLayout(null, null, "PRES_FOOT", "FILE_FOOT"));
        byte[] footer = encoder.footerBytes();
        String expected = "PRES_FOOTFILE_FOOT";
        assertArrayEquals(expected.getBytes(), footer);
    }

    @Test
    public void testFooterBytesWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testIsStartedLifecycle() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        assertFalse(encoder.isStarted());
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse(encoder.isStarted());
    }

    /** --------------------------------------------------------------------- *
     *  3.  Edge‑case and exception handling tests
     *  --------------------------------------------------------------------- */

    @Test
    public void testEncodeWithNullLayoutThrowsNPE() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        try {
            encoder.encode("anything");
            fail("Expected NullPointerException when layout is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testEncodeWhenLayoutReturnsNullString() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        Layout<String> layout = new Layout<String>() {
            @Override public String doLayout(String event) { return null; }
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
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        encoder.setLayout(layout);
        // Converting a null string to bytes yields a NullPointerException inside
        // String.getBytes(). The encoder does not guard against it – we verify the
        // exception is propagated.
        try {
            encoder.encode("ignored");
            fail("Expected NullPointerException because layout.doLayout returned null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testConvertToBytesUsesSpecifiedCharset() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setCharset(StandardCharsets.UTF_16);
        // Use reflection to call the private convertToBytes method
        // (allowed because we are testing internal behaviour)
        try {
            java.lang.reflect.Method m = LayoutWrappingEncoder.class
                    .getDeclaredMethod("convertToBytes", String.class);
            m.setAccessible(true);
            byte[] bytes = (byte[]) m.invoke(encoder, "abc");
            assertArrayEquals("abc".getBytes(StandardCharsets.UTF_16), bytes);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testSetImmediateFlushLogsWarnings() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        // The method always logs two warnings; we verify that they are recorded
        // by a RecordingContextAware parent.
        RecordingContextAware parent = new RecordingContextAware();
        encoder.setParent(parent);
        encoder.setImmediateFlush(true);
        // The two warnings are added in sequence; the last one overwrites the field,
        // but we just need to ensure at least one warning was recorded.
        assertNotNull(parent.lastWarn);
        assertTrue(parent.lastWarn.contains("immediateFlush"));
    }

    @Test
    public void testStartPropagatesImmediateFlushToOutputStreamAppender() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setImmediateFlush(false); // set the flag

        // Create a real OutputStreamAppender (no real output stream needed)
        OutputStreamAppender<String> appender = new OutputStreamAppender<String>() {
            // No need to override anything; we just want to observe the flag.
        };
        // Default immediateFlush is true; we will check that start() changes it.
        assertTrue(appender.isImmediateFlush());

        // Register the appender as the parent
        encoder.setParent(appender);
        encoder.start();

        // After start() the flag should have been set to false
        assertFalse(appender.isImmediateFlush());
    }

    @Test
    public void testStartLogsErrorWhenParentIsNotOutputStreamAppender() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setImmediateFlush(true);
        RecordingContextAware bogusParent = new RecordingContextAware();
        encoder.setParent(bogusParent);
        encoder.start();
        assertNotNull(bogusParent.lastError);
        assertTrue(bogusParent.lastError.contains("Could not set the \"immediateFlush\""));
    }

    /** --------------------------------------------------------------------- *
     *  4.  Comprehensive test covering header/footer with mixed nulls
     *  --------------------------------------------------------------------- */

    @Test
    public void testHeaderAndFooterMixedNullValues() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(new SimpleStringLayout(
                "FILE_HDR",          // file header
                null,               // presentation header (null)
                "PRES_FOOT",        // presentation footer
                null                // file footer (null)
        ));
        // Header should contain only file header + line separator
        byte[] header = encoder.headerBytes();
        String expectedHeader = "FILE_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedHeader.getBytes(), header);

        // Footer should contain only presentation footer
        byte[] footer = encoder.footerBytes();
        String expectedFooter = "PRES_FOOT";
        assertArrayEquals(expectedFooter.getBytes(), footer);
    }
}
