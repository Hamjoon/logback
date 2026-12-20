package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class LayoutWrappingEncoderTest {

    /**
     * Simple concrete Layout implementation used for the tests.
     */
    private static class SimpleLayout extends ContextAwareBase implements Layout<String> {

        private final String fileHeader;
        private final String presentationHeader;
        private final String presentationFooter;
        private final String fileFooter;
        private final Charset charset;

        SimpleLayout(String fileHeader, String presentationHeader,
                     String presentationFooter, String fileFooter) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
            this.charset = null;
        }

        @Override
        public String doLayout(String event) {
            return event; // simple echo layout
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
            return "text/plain";
        }

        // LifeCycle methods – no‑op for the test
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /**
     * Minimal OutputStreamAppender subclass that records the value passed to
     * {@code setImmediateFlush}. This allows us to verify that
     * {@link LayoutWrappingEncoder#start()} forwards the flag correctly.
     */
    private static class TestOutputStreamAppender<E> extends OutputStreamAppender<E> {
        Boolean immediateFlushSeen = null;

        @Override
        public void setImmediateFlush(boolean immediateFlush) {
            this.immediateFlushSeen = immediateFlush;
            super.setImmediateFlush(immediateFlush);
        }

        // The abstract {@code subAppend} method must be implemented.
        @Override
        protected void subAppend(E event) {
            // No actual appending needed for the test.
        }

        // Helper to install a dummy output stream.
        void installDummyStream() {
            setOutputStream(new ByteArrayOutputStream());
        }
    }

    /**
     * Helper to retrieve the list of {@link Status} objects added to a
     * {@link ContextAwareBase}. The concrete {@code StatusManager} implementation
     * used by Logback provides a {@code getCopyOfStatusList()} method, but the
     * API is not part of the public contract. For the purpose of this test we
     * rely on the fact that the default {@code StatusManager} is an instance of
     * {@code ch.qos.logback.core.status.SimpleStatusManager}, which exposes the
     * method via reflection.
     */
    @SuppressWarnings("unchecked")
    private static List<Status> getStatusList(ContextAwareBase ca) throws Exception {
        StatusManager sm = ca.getStatusManager();
        java.lang.reflect.Method m = sm.getClass().getMethod("getCopyOfStatusList");
        return (List<Status>) m.invoke(sm);
    }

    @Test
    public void headerBytes_returnsNullWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        // layout is not set -> null
        assertNull("headerBytes should be null when layout is null", encoder.headerBytes());
    }

    @Test
    public void headerBytes_combinesHeadersAndAddsLineSeparator() {
        SimpleLayout layout = new SimpleLayout("FILE_HDR", "PRES_HDR", null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        String headerStr = new String(header);
        // Expect file header + presentation header + line separator
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, headerStr);
    }

    @Test
    public void headerBytes_withoutAnyHeaderReturnsEmptyByteArray() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
    }

    @Test
    public void footerBytes_combinesPresentationAndFileFooter() {
        SimpleLayout layout = new SimpleLayout(null, null, "PRES_FOOT", "FILE_FOOT");
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] footer = encoder.footerBytes();
        assertNotNull(footer);
        String footerStr = new String(footer);
        assertEquals("PRES_FOOTFILE_FOOT", footerStr);
    }

    @Test
    public void encode_usesDefaultCharsetWhenNoneIsSet() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        // no charset set – should use platform default
        byte[] bytes = encoder.encode("testMessage");
        assertArrayEquals("testMessage".getBytes(), bytes);
    }

    @Test
    public void encode_usesSpecifiedCharset() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        encoder.setCharset(StandardCharsets.UTF_16BE);

        byte[] bytes = encoder.encode("αβγ"); // some non‑ASCII characters
        assertArrayEquals("αβγ".getBytes(StandardCharsets.UTF_16BE), bytes);
    }

    @Test
    public void start_setsStartedFlag() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        assertFalse(encoder.isStarted());
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());
    }

    @Test
    public void stop_clearsStartedFlag() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse("Encoder should not be started after stop()", encoder.isStarted());
    }

    @Test
    public void start_propagatesImmediateFlushToParentAppender() throws Exception {
        // Prepare encoder with immediateFlush set to false
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setImmediateFlush(false);

        // Create a TestOutputStreamAppender and install a dummy stream
        TestOutputStreamAppender<String> parentAppender = new TestOutputStreamAppender<>();
        parentAppender.installDummyStream();

        // Wire the parent into the encoder
        encoder.setParent(parentAppender);

        // Invoke start – this should call setImmediateFlush on the parent
        encoder.start();

        assertNotNull("Parent appender should have seen setImmediateFlush call",
                parentAppender.immediateFlushSeen);
        assertEquals(Boolean.FALSE, parentAppender.immediateFlushSeen);
    }

    @Test
    public void start_withNonAppenderParentAddsErrorStatus() throws Exception {
        // Encoder with immediateFlush set
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setImmediateFlush(true);

        // Create a dummy ContextAware that is NOT an OutputStreamAppender
        ContextAware dummyParent = new ContextAwareBase();

        // Attach dummy parent
        encoder.setParent(dummyParent);

        // Start encoder – should add an error status
        encoder.start();

        // Verify that an error status was recorded
        List<Status> statuses = getStatusList((ContextAwareBase) encoder);
        boolean foundError = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertTrue("An error status should be recorded when parent is not an OutputStreamAppender", foundError);
    }

    @Test
    public void setImmediateFlush_logsTwoWarnings() throws Exception {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Call setImmediateFlush – it should add two warnings
        encoder.setImmediateFlush(true);

        List<Status> statuses = getStatusList((ContextAwareBase) encoder);
        long warnCount = statuses.stream()
                .filter(s -> s.getLevel() == Status.WARN)
                .count();
        assertEquals("Two warnings should be added", 2, warnCount);
    }
}
