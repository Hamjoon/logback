package ch.qos.logback.core.encoder;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link LayoutWrappingEncoder}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods and their basic functionality.</li>
 *   <li>Edge‑cases such as {@code null} layout, {@code null} charset and empty headers.</li>
 *   <li>Behaviour of {@code setImmediateFlush} and {@code start} when a parent appender is present or absent.</li>
 * </ul>
 */
public class LayoutWrappingEncoderTest {

    private LayoutWrappingEncoder<String> encoder;
    private TestLayout layout;

    /** Simple concrete Layout implementation used in the tests. */
    private static class TestLayout extends ContextAwareBase implements Layout<String> {
        private String fileHeader;
        private String presentationHeader;
        private String presentationFooter;
        private String fileFooter;
        private boolean started = false;

        TestLayout(String fileHeader, String presentationHeader,
                   String presentationFooter, String fileFooter) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
        }

        @Override public String doLayout(String event) {
            return event == null ? "null-event" : event;
        }

        @Override public String getFileHeader() { return fileHeader; }
        @Override public String getPresentationHeader() { return presentationHeader; }
        @Override public String getPresentationFooter() { return presentationFooter; }
        @Override public String getFileFooter() { return fileFooter; }
        @Override public String getContentType() { return "text/plain"; }

        // LifeCycle methods
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Dummy ContextAware implementation that is NOT an OutputStreamAppender. */
    private static class DummyContextAware extends ContextAwareBase {}

    @Before
    public void setUp() {
        encoder = new LayoutWrappingEncoder<>();
        layout = new TestLayout("FILE_HDR", "PRES_HDR", "PRES_FTR", "FILE_FTR");
        encoder.setLayout(layout);
    }

    // ------------------------------------------------------------------------
    //  Public method signatures (extracted from the source)
    // ------------------------------------------------------------------------
    // public Layout<E> getLayout()
    // public void setLayout(Layout<E> layout)
    // public Charset getCharset()
    // public void setCharset(Charset charset)
    // public void setImmediateFlush(boolean immediateFlush)
    // public byte[] headerBytes()
    // public byte[] footerBytes()
    // public byte[] encode(E event)
    // public boolean isStarted()
    // public void start()
    // public void stop()
    // public void setParent(ContextAware parent)

    // ------------------------------------------------------------------------
    //  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testGetSetLayout() {
        Layout<String> newLayout = new TestLayout(null, null, null, null);
        encoder.setLayout(newLayout);
        assertSame(newLayout, encoder.getLayout());
    }

    @Test
    public void testGetSetCharset() {
        Charset cs = StandardCharsets.UTF_8;
        encoder.setCharset(cs);
        assertEquals(cs, encoder.getCharset());

        // reset to null and verify
        encoder.setCharset(null);
        assertNull(encoder.getCharset());
    }

    @Test
    public void testEncodeUsesLayoutAndCharset() {
        encoder.setCharset(StandardCharsets.UTF_8);
        String msg = "hello world";
        byte[] bytes = encoder.encode(msg);
        assertArrayEquals(msg.getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testEncodeUsesDefaultCharsetWhenNoneSet() {
        String msg = "default charset test";
        byte[] expected = msg.getBytes(); // platform default
        assertArrayEquals(expected, encoder.encode(msg));
    }

    @Test
    public void testHeaderBytesWithAllHeadersPresent() {
        // layout provides fileHeader and presentationHeader
        byte[] header = encoder.headerBytes();
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytesWithSomeHeadersNull() {
        Layout<String> partialLayout = new TestLayout(null, "PRES_HDR", null, null);
        encoder.setLayout(partialLayout);
        byte[] header = encoder.headerBytes();
        // only presentationHeader is non‑null, line separator must still be added
        String expected = "PRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytesWhenAllHeadersNull() {
        Layout<String> emptyLayout = new TestLayout(null, null, null, null);
        encoder.setLayout(emptyLayout);
        byte[] header = encoder.headerBytes();
        // No header text, no line separator
        assertArrayEquals(new byte[0], header);
    }

    @Test
    public void testHeaderBytesWhenLayoutIsNull() {
        encoder.setLayout(null);
        assertNull(encoder.headerBytes());
    }

    @Test
    public void testFooterBytesWithAllFootersPresent() {
        // layout provides presentationFooter and fileFooter
        byte[] footer = encoder.footerBytes();
        String expected = "PRES_FTRFILE_FTR";
        assertArrayEquals(expected.getBytes(), footer);
    }

    @Test
    public void testFooterBytesWhenFootersNull() {
        Layout<String> emptyLayout = new TestLayout(null, null, null, null);
        encoder.setLayout(emptyLayout);
        byte[] footer = encoder.footerBytes();
        assertArrayEquals(new byte[0], footer);
    }

    @Test
    public void testFooterBytesWhenLayoutIsNull() {
        encoder.setLayout(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testIsStartedBeforeStart() {
        assertFalse(encoder.isStarted());
    }

    @Test
    public void testStartAndStopToggleStartedFlag() {
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse(encoder.isStarted());
    }

    @Test
    public void testSetParentAndStartWithOutputStreamAppender() {
        // Prepare a real OutputStreamAppender (no actual output stream needed)
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        // The appender expects a Context – we can give it a dummy one.
        Context dummyContext = new Context() {
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public StatusManager getStatusManager() { return null; }
        };
        appender.setContext(dummyContext);
        // Ensure the default immediateFlush is true
        assertTrue(appender.isImmediateFlush());

        // Set immediateFlush on encoder and then start
        encoder.setImmediateFlush(false);
        encoder.setParent(appender);
        encoder.start();

        // The appender should now have immediateFlush == false
        assertFalse(appender.isImmediateFlush());
        assertTrue(encoder.isStarted());
    }

    @Test
    public void testStartWithNonAppenderParentLogsError() {
        DummyContextAware dummy = new DummyContextAware();
        encoder.setImmediateFlush(true);
        encoder.setParent(dummy);
        // No exception should be thrown; the encoder should still start
        encoder.start();
        assertTrue(encoder.isStarted());
        // immediateFlush field is kept but cannot be propagated – we just verify state
        // (the error is logged internally, which we cannot capture without a mock)
    }

    @Test
    public void testSetImmediateFlushEmitsWarningsAndStoresValue() {
        // The method adds warnings via addWarn – we cannot capture them without a mock,
        // but we can verify that the internal Boolean is set.
        encoder.setImmediateFlush(true);
        // Use reflection to read the private field (allowed in test code)
        try {
            java.lang.reflect.Field f = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
            f.setAccessible(true);
            Boolean stored = (Boolean) f.get(encoder);
            assertEquals(Boolean.TRUE, stored);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------------
    //  Edge‑case tests for charset handling
    // ------------------------------------------------------------------------

    @Test
    public void testHeaderBytesUsesSpecifiedCharset() {
        encoder.setCharset(StandardCharsets.UTF_16);
        byte[] header = encoder.headerBytes();
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_16), header);
    }

    @Test
    public void testFooterBytesUsesSpecifiedCharset() {
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        byte[] footer = encoder.footerBytes();
        String expected = "PRES_FTRFILE_FTR";
        assertArrayEquals(expected.getBytes(StandardCharsets.ISO_8859_1), footer);
    }

    @Test
    public void testEncodeWithNullEvent() {
        // Layout returns a constant string for null events
        encoder.setLayout(new TestLayout(null, null, null, null) {
            @Override public String doLayout(String event) { return "null-event"; }
        });
        byte[] result = encoder.encode(null);
        assertArrayEquals("null-event".getBytes(), result);
    }

    // ------------------------------------------------------------------------
    //  Helper assertions for readability
    // ------------------------------------------------------------------------

    private static void assertArrayEquals(String expected, byte[] actual, Charset cs) {
        assertArrayEquals(expected.getBytes(cs), actual);
    }
}
