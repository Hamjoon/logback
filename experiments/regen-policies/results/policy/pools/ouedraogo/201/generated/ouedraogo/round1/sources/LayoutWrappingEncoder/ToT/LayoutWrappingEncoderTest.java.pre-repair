package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link LayoutWrappingEncoder}.
 *
 * The tests cover:
 * <ul>
 *   <li>header/footer generation with various combinations of layout header/footer strings</li>
 *   <li>character‑set handling (default charset vs explicit charset)</li>
 *   <li>encoding of an event via {@code encode}</li>
 *   <li>life‑cycle behaviour: {@code start()}, {@code stop()}, {@code isStarted()}</li>
 *   <li>interaction with a parent {@link OutputStreamAppender} when {@code immediateFlush} is set</li>
 *   <li>graceful handling when the parent does not implement {@code OutputStreamAppender}</li>
 * </ul>
 *
 * No third‑party mocking framework is used – only concrete classes that can be
 * instantiated directly. Simple stub implementations of {@link Layout} and
 * {@link ContextAware} are provided as private static classes inside the test.
 */
public class LayoutWrappingEncoderTest {

    /* -----------------------------------------------------------
     *  Simple stub implementations required for the tests
     * ----------------------------------------------------------- */

    /** Minimal {@link Layout} implementation that records supplied header/footer values. */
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

        @Override public String getFileHeader() { return fileHeader; }
        @Override public String getPresentationHeader() { return presentationHeader; }
        @Override public String getPresentationFooter() { return presentationFooter; }
        @Override public String getFileFooter() { return fileFooter; }
        @Override public String getContentType() { return null; }

        @Override public String doLayout(String event) {
            // For the purpose of the tests we simply return the event string.
            return event;
        }

        // ----- LifeCycle -------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop()  { started = false; }
        @Override public boolean isStarted() { return started; }

        // ----- ContextAware (no‑op implementations) ----------------------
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

    /** Very small {@link ContextAware} implementation that just records added statuses. */
    private static class SimpleContextAware implements ContextAware {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) { statuses.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        List<Status> getStatuses() { return statuses; }
    }

    /** Helper to create an {@link OutputStreamAppender} with an in‑memory stream. */
    private static OutputStreamAppender<String> createAppender() {
        OutputStreamAppender<String> appender = new OutputStreamAppender<String>() {
            // The abstract superclass UnsynchronizedAppenderBase already implements
            // the required methods; we only need a concrete instance.
        };
        // Attach a dummy output stream so that the appender can be started without NPE.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        appender.setOutputStream(baos);
        return appender;
    }

    /* -----------------------------------------------------------
     *  Test cases
     * ----------------------------------------------------------- */

    @Test
    public void testHeaderBytes_WithBothHeaders_AppendsLineSeparator() {
        SimpleLayout layout = new SimpleLayout("FILE_HDR", "PRES_HDR", null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] header = encoder.headerBytes();
        assertNotNull("Header should not be null when layout provides data", header);

        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytes_WithSingleHeader_StillAppendsLineSeparator() {
        SimpleLayout layout = new SimpleLayout(null, "ONLY_PRES_HDR", null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] header = encoder.headerBytes();
        assertNotNull(header);

        String expected = "ONLY_PRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytes_WithNoHeaders_ReturnsNull() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        assertNull("Header should be null when both layout headers are null", encoder.headerBytes());
    }

    @Test
    public void testHeaderBytes_WithNullLayout_ReturnsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull("Header should be null when layout itself is null", encoder.headerBytes());
    }

    @Test
    public void testFooterBytes_WithBothFooters() {
        SimpleLayout layout = new SimpleLayout(null, null, "PRES_FOOT", "FILE_FOOT");
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] footer = encoder.footerBytes();
        assertNotNull(footer);

        String expected = "PRES_FOOTFILE_FOOT";
        assertArrayEquals(expected.getBytes(), footer);
    }

    @Test
    public void testFooterBytes_WithNullLayout_ReturnsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testEncode_UsesDefaultCharsetWhenNoneSet() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        // No charset set – should use platform default (we cannot predict it, but we can
        // compare round‑trip using the same default).
        String event = "sample event";

        byte[] encoded = encoder.encode(event);
        assertNotNull(encoded);
        assertArrayEquals(event.getBytes(), encoded);
    }

    @Test
    public void testEncode_WithExplicitCharset() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        Charset utf8 = Charset.forName("UTF-8");
        encoder.setCharset(utf8);

        String event = "äöüß"; // characters that differ between charsets
        byte[] encoded = encoder.encode(event);
        assertNotNull(encoded);
        assertArrayEquals(event.getBytes(utf8), encoded);
    }

    @Test
    public void testStart_SetsParentImmediateFlushWhenParentIsAppender() {
        // Arrange
        OutputStreamAppender<String> parentAppender = createAppender();
        parentAppender.setImmediateFlush(false); // start with false
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setParent(parentAppender);
        encoder.setImmediateFlush(true); // request true

        // Act
        encoder.start();

        // Assert
        assertTrue("Encoder should be started", encoder.isStarted());
        assertTrue("Parent appender's immediateFlush must now be true", parentAppender.isImmediateFlush());
    }

    @Test
    public void testStart_WithNonAppenderParentDoesNotThrowAndStartsEncoder() {
        SimpleContextAware dummyParent = new SimpleContextAware();
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setParent(dummyParent);
        encoder.setImmediateFlush(true);

        // No exception should be thrown and encoder should be started.
        encoder.start();

        assertTrue("Encoder must be started even when parent is not an OutputStreamAppender", encoder.isStarted());
    }

    @Test
    public void testStop_ResetsStartedFlag() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder should report not started after stop()", encoder.isStarted());
    }

    @Test
    public void testHeaderBytes_AppendsLineSeparatorOnlyWhenNeeded() {
        // Only file header present – line separator must be added.
        SimpleLayout layout = new SimpleLayout("FILE_HDR", null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        String expected = "FILE_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), header);
    }

    @Test
    public void testHeaderBytes_NoLineSeparatorWhenEmptyStringHeaders() {
        // Empty strings are not null, they are appended; line separator should still appear.
        SimpleLayout layout = new SimpleLayout("", "", null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);

        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        String expected = "" + CoreConstants.LINE_SEPARATOR; // just the line separator
        assertArrayEquals(expected.getBytes(), header);
    }
}
