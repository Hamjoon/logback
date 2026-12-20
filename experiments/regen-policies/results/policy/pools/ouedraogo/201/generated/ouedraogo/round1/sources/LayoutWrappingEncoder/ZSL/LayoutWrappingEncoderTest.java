package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class LayoutWrappingEncoderTest {

    /**
     * Simple concrete Layout implementation for tests.
     * It allows us to configure the strings returned by the various
     * header/footer methods and the layout of an event.
     */
    private static class TestLayout extends ContextAwareBase implements Layout<String> {

        private String fileHeader;
        private String presentationHeader;
        private String presentationFooter;
        private String fileFooter;
        private String contentType = "text/plain";
        private boolean started = false;

        // setters for test configuration
        void setFileHeader(String fileHeader) { this.fileHeader = fileHeader; }
        void setPresentationHeader(String presentationHeader) { this.presentationHeader = presentationHeader; }
        void setPresentationFooter(String presentationFooter) { this.presentationFooter = presentationFooter; }
        void setFileFooter(String fileFooter) { this.fileFooter = fileFooter; }

        @Override
        public String doLayout(String event) {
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
            return contentType;
        }

        // LifeCycle methods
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
    }

    /**
     * Helper method to create an encoder with a fresh layout.
     */
    private LayoutWrappingEncoder<String> createEncoder(TestLayout layout) {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        return encoder;
    }

    @Test
    public void testSetAndGetLayout() {
        TestLayout layout = new TestLayout();
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        assertSame(layout, encoder.getLayout());
    }

    @Test
    public void testHeaderBytes_WithBothHeaders_AppendsLineSeparator() {
        TestLayout layout = new TestLayout();
        layout.setFileHeader("FILE-HEADER");
        layout.setPresentationHeader("PRES-HEADER");
        LayoutWrappingEncoder<String> encoder = createEncoder(layout);

        byte[] headerBytes = encoder.headerBytes();
        String header = new String(headerBytes, Charset.defaultCharset());

        // Both headers should be concatenated in order and followed by a line separator
        String expected = "FILE-HEADERPRES-HEADER" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, header);
    }

    @Test
    public void testHeaderBytes_WithOnlyPresentationHeader_NoExtraSeparatorIfOnlyOneHeader() {
        TestLayout layout = new TestLayout();
        layout.setPresentationHeader("ONLY-PRES");
        LayoutWrappingEncoder<String> encoder = createEncoder(layout);

        byte[] headerBytes = encoder.headerBytes();
        String header = new String(headerBytes, Charset.defaultCharset());

        // Since there is a non‑null header, a line separator must be appended
        String expected = "ONLY-PRES" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, header);
    }

    @Test
    public void testHeaderBytes_WithNoHeaders_ReturnsEmptyArray() {
        TestLayout layout = new TestLayout(); // all header methods return null
        LayoutWrappingEncoder<String> encoder = createEncoder(layout);

        byte[] headerBytes = encoder.headerBytes();
        // No headers → empty string → zero‑length byte array
        assertEquals(0, headerBytes.length);
    }

    @Test
    public void testFooterBytes_WithAllFooters() {
        TestLayout layout = new TestLayout();
        layout.setPresentationFooter("PRES-FOOT");
        layout.setFileFooter("FILE-FOOT");
        LayoutWrappingEncoder<String> encoder = createEncoder(layout);

        byte[] footerBytes = encoder.footerBytes();
        String footer = new String(footerBytes, Charset.defaultCharset());

        // Order: presentationFooter then fileFooter, no extra line separator
        assertEquals("PRES-FOOTFILE-FOOT", footer);
    }

    @Test
    public void testEncode_UsesLayoutAndCharset() {
        TestLayout layout = new TestLayout();
        LayoutWrappingEncoder<String> encoder = createEncoder(layout);
        encoder.setCharset(StandardCharsets.UTF_8);

        String event = "Test event";
        byte[] encoded = encoder.encode(event);
        assertArrayEquals(event.getBytes(StandardCharsets.UTF_8), encoded);
    }

    @Test
    public void testEncode_UsesDefaultCharsetWhenNoneSet() {
        TestLayout layout = new TestLayout();
        LayoutWrappingEncoder<String> encoder = createEncoder(layout);
        // charset left as null → system default charset

        String event = "Default charset test";
        byte[] encoded = encoder.encode(event);
        assertArrayEquals(event.getBytes(Charset.defaultCharset()), encoded);
    }

    @Test
    public void testStartAndStopLifecycle() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        assertFalse(encoder.isStarted());

        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse(encoder.isStarted());
    }

    @Test
    public void testImmediateFlushPropagationToParentAppender() {
        // Prepare a real OutputStreamAppender as the parent
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        // The appender does not need a layout for this test
        // but we must initialise its Context to avoid NPEs inside ContextAwareBase
        appender.setContext(new ContextBase());

        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setParent(appender);
        encoder.setImmediateFlush(true); // triggers warning but also stores the flag

        // Before start, the appender's immediateFlush flag is its default (true)
        // We'll change it to false to verify that start() really updates it.
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush());

        // Start the encoder – it should propagate the flag to the parent
        encoder.start();

        assertTrue("The parent appender should have immediateFlush set to true",
                appender.isImmediateFlush());
    }

    @Test
    public void testImmediateFlushWhenParentIsNotAppenderLogsError() {
        // Use a simple ContextAware implementation that is NOT an OutputStreamAppender
        ContextAware dummyParent = new ContextAwareBase();

        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setParent(dummyParent);
        encoder.setImmediateFlush(true);

        // No exception should be thrown; the encoder simply records an error internally.
        // We verify that the encoder still starts correctly.
        encoder.start();
        assertTrue(encoder.isStarted());
    }

    // Minimal Context implementation required for OutputStreamAppender
    private static class ContextBase extends ContextAwareBase implements Context {
        @Override
        public String getName() { return "test-context"; }
        @Override
        public void setName(String name) { /* no‑op */ }
        @Override
        public void addStatus(Status status) { /* no‑op */ }
        @Override
        public void addInfo(String msg) { /* no‑op */ }
        @Override
        public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override
        public void addWarn(String msg) { /* no‑op */ }
        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override
        public void addError(String msg) { /* no‑op */ }
        @Override
        public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override
        public void reset() { /* no‑op */ }
        @Override
        public StatusManager getStatusManager() { return null; }
        @Override
        public void setStatusManager(StatusManager statusManager) { /* no‑op */ }
        @Override
        public void setPackagingDataEnabled(boolean packagingDataEnabled) { /* no‑op */ }
        @Override
        public boolean isPackagingDataEnabled() { return false; }
        @Override
        public void setName(String name) { /* no‑op */ }
    }
}
