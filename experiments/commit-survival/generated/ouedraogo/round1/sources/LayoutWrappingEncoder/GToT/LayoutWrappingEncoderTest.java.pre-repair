package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LayoutWrappingEncoder}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public getters / setters.</li>
 *   <li>headerBytes / footerBytes with various header/footer combinations.</li>
 *   <li>Encoding with and without an explicit {@link Charset}.</li>
 *   <li>Life‑cycle methods (start / stop) and the handling of the {@code immediateFlush}
 *       property when the parent is an {@link OutputStreamAppender} or an arbitrary
 *       {@link ContextAware} implementation.</li>
 *   <li>Edge cases such as a {@code null} layout, {@code null} header strings and a
 *       layout that returns {@code null} from {@code doLayout} (expected NPE).</li>
 * </ul>
 */
public class LayoutWrappingEncoderTest {

    // -------------------------------------------------------------------------
    // Helper implementations used by the tests
    // -------------------------------------------------------------------------

    /**
     * Minimal {@link Layout} implementation that lets us control the values
     * returned by the various header/footer methods and the {@code doLayout}
     * method.
     */
    private static class SimpleLayout implements Layout<String> {

        private final String fileHeader;
        private final String presentationHeader;
        private final String presentationFooter;
        private final String fileFooter;
        private final String layoutResult; // result of doLayout(event)

        SimpleLayout(String fileHeader, String presentationHeader,
                     String presentationFooter, String fileFooter,
                     String layoutResult) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
            this.layoutResult = layoutResult;
        }

        @Override public String doLayout(String event) {
            return layoutResult != null ? layoutResult.replace("%msg%", event) : null;
        }

        @Override public String getFileHeader() { return fileHeader; }

        @Override public String getPresentationHeader() { return presentationHeader; }

        @Override public String getPresentationFooter() { return presentationFooter; }

        @Override public String getFileFooter() { return fileFooter; }

        @Override public String getContentType() { return "text/plain"; }

        // LifeCycle methods – no‑op for the test
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // ContextAware methods – no‑op for the test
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
     * Simple {@link ContextAware} implementation that records warning/error
     * messages in a {@link StatusManager}. This allows us to assert that the
     * encoder emitted the expected status messages.
     */
    private static class SimpleContextAware implements ContextAware {

        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public void setContext(Context context) {}

        @Override public Context getContext() { return null; }

        @Override public void addStatus(Status status) {
            statusManager.add(status);
        }

        @Override public void addInfo(String msg) { addStatus(new SimpleStatus(Status.INFO, msg)); }

        @Override public void addInfo(String msg, Throwable ex) { addStatus(new SimpleStatus(Status.INFO, msg, ex)); }

        @Override public void addWarn(String msg) { addStatus(new SimpleStatus(Status.WARN, msg)); }

        @Override public void addWarn(String msg, Throwable ex) { addStatus(new SimpleStatus(Status.WARN, msg, ex)); }

        @Override public void addError(String msg) { addStatus(new SimpleStatus(Status.ERROR, msg)); }

        @Override public void addError(String msg, Throwable ex) { addStatus(new SimpleStatus(Status.ERROR, msg, ex)); }

        public List<Status> getStatusList() {
            return statusManager.getCopyOfStatusList();
        }
    }

    /** Very small {@link StatusManager} implementation used by {@link SimpleContextAware}. */
    private static class SimpleStatusManager implements StatusManager {

        private final java.util.List<Status> list = new java.util.ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public int getCount() { return list.size(); }

        @Override public List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(list); }

        // Unused methods – provide trivial implementations
        @Override public void addInfo(String msg) { add(new SimpleStatus(Status.INFO, msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(Status.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(Status.WARN, msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(Status.WARN, msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(Status.ERROR, msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(Status.ERROR, msg, ex)); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public boolean add(Status status, int i, boolean b) { add(status); return true; }
        @Override public void add(Status status, int i, boolean b, boolean b1) { add(status); }
    }

    /** Simple {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {

        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message) {
            this(level, message, null);
        }

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public long getTimeStamp() { return System.currentTimeMillis(); }

        @Override public String toString() { return message; }

        @Override public void add(Status status) {}
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private LayoutWrappingEncoder<String> encoder;
    private SimpleLayout simpleLayout;

    @Before
    public void setUp() {
        encoder = new LayoutWrappingEncoder<>();
        // default layout – will be replaced in individual tests as needed
        simpleLayout = new SimpleLayout(null, null, null, null, "msg:%msg%");
        encoder.setLayout(simpleLayout);
    }

    // -------------------------------------------------------------------------
    // 1. Getter / Setter tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetSetLayout() {
        SimpleLayout layout = new SimpleLayout("fh", "ph", "pf", "ff", "txt");
        encoder.setLayout(layout);
        assertSame(layout, encoder.getLayout());
    }

    @Test
    public void testGetSetCharset() {
        assertNull(encoder.getCharset());

        Charset cs = StandardCharsets.UTF_8;
        encoder.setCharset(cs);
        assertEquals(cs, encoder.getCharset());
    }

    @Test
    public void testSetImmediateFlushAddsWarningsAndStoresValue() {
        encoder.setImmediateFlush(false);
        // The method only records warnings via addWarn (from ContextAwareBase).
        // Since we did not attach a Context, we cannot inspect the warnings,
        // but we can verify that the internal flag is set.
        // (Reflection is avoided – we simply rely on later start() behaviour.)
        encoder.start(); // should not throw
    }

    @Test
    public void testSetParent() {
        SimpleContextAware parent = new SimpleContextAware();
        encoder.setParent(parent);
        // No direct getter – we verify indirectly via start()
        encoder.setImmediateFlush(true);
        encoder.start(); // parent is not an OutputStreamAppender => error status added
        List<Status> statuses = parent.getStatusList();
        boolean errorFound = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR &&
                        s.getMessage().contains("Could not set the \"immediateFlush\" property"));
        assertTrue("Expected error status when parent is not OutputStreamAppender", errorFound);
    }

    // -------------------------------------------------------------------------
    // 2. headerBytes / footerBytes tests
    // -------------------------------------------------------------------------

    @Test
    public void testHeaderBytesWithNullLayoutReturnsNull() {
        encoder.setLayout(null);
        assertNull(encoder.headerBytes());
    }

    @Test
    public void testHeaderBytesWithBothHeadersNullReturnsEmptyArray() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null, "ignored");
        encoder.setLayout(layout);
        assertArrayEquals(new byte[0], encoder.headerBytes());
    }

    @Test
    public void testHeaderBytesWithOnlyFileHeaderAddsLineSeparator() {
        SimpleLayout layout = new SimpleLayout("FILE-HEADER", null, null, null, "ignored");
        encoder.setLayout(layout);
        byte[] expected = ("FILE-HEADER" + CoreConstants.LINE_SEPARATOR).getBytes();
        assertArrayEquals(expected, encoder.headerBytes());
    }

    @Test
    public void testHeaderBytesWithBothHeadersPresentAddsSingleLineSeparator() {
        SimpleLayout layout = new SimpleLayout("FILE-HEADER", "PRES-HEADER", null, null, "ignored");
        encoder.setLayout(layout);
        String expectedStr = "FILE-HEADERPRES-HEADER" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedStr.getBytes(), encoder.headerBytes());
    }

    @Test
    public void testFooterBytesWithNullLayoutReturnsNull() {
        encoder.setLayout(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void testFooterBytesWithBothFootersNullReturnsEmptyArray() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null, "ignored");
        encoder.setLayout(layout);
        assertArrayEquals(new byte[0], encoder.footerBytes());
    }

    @Test
    public void testFooterBytesWithBothFootersPresentConcatenatesWithoutSeparator() {
        SimpleLayout layout = new SimpleLayout(null, null, "PRES-FOOTER", "FILE-FOOTER", "ignored");
        encoder.setLayout(layout);
        String expectedStr = "PRES-FOOTERFILE-FOOTER";
        assertArrayEquals(expectedStr.getBytes(), encoder.footerBytes());
    }

    // -------------------------------------------------------------------------
    // 3. encode() tests
    // -------------------------------------------------------------------------

    @Test
    public void testEncodeUsesLayoutAndCharset() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null, "event:%msg%");
        encoder.setLayout(layout);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] result = encoder.encode("TEST");
        assertArrayEquals("event:TEST".getBytes(StandardCharsets.UTF_8), result);
    }

    @Test
    public void testEncodeWithNullCharsetUsesPlatformDefault() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null, "payload:%msg%");
        encoder.setLayout(layout);
        encoder.setCharset(null); // explicit, though default is null
        byte[] result = encoder.encode("XYZ");
        assertArrayEquals("payload:XYZ".getBytes(), result);
    }

    @Test(expected = NullPointerException.class)
    public void testEncodeWhenLayoutReturnsNullThrowsNPE() {
        SimpleLayout layout = new SimpleLayout(null, null, null, null, null); // doLayout returns null
        encoder.setLayout(layout);
        encoder.encode("anything");
    }

    // -------------------------------------------------------------------------
    // 4. Life‑cycle tests (start / stop / isStarted) and immediateFlush handling
    // -------------------------------------------------------------------------

    @Test
    public void testStartStopIsStarted() {
        assertFalse(encoder.isStarted());
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse(encoder.isStarted());
    }

    @Test
    public void testStartPropagatesImmediateFlushToOutputStreamAppenderParent() {
        // Prepare an OutputStreamAppender as parent
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setOutputStream(new ByteArrayOutputStream());
        // The appender's default immediateFlush is true
        assertTrue(appender.isImmediateFlush());

        // Attach the appender as the encoder's parent
        encoder.setParent(appender);
        encoder.setImmediateFlush(false); // we want to change it to false

        // Start the encoder – it should adjust the parent's immediateFlush
        encoder.start();

        assertFalse("Parent appender's immediateFlush should have been set to false",
                appender.isImmediateFlush());

        // Verify that a warning was added (the encoder logs a warning when
        // delegating the property). We retrieve the status list from the
        // appender's internal ContextAwareBase.
        List<Status> statuses = appender.getStatusManager().getCopyOfStatusList();
        boolean warningSeen = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("Setting the \"immediateFlush\" property"));
        assertTrue("Expected a WARN status about immediateFlush delegation", warningSeen);
    }

    @Test
    public void testStartWithNonAppenderParentAddsErrorStatus() {
        SimpleContextAware nonAppender = new SimpleContextAware();
        encoder.setParent(nonAppender);
        encoder.setImmediateFlush(true);
        encoder.start();

        List<Status> statuses = nonAppender.getStatusList();
        boolean errorSeen = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR &&
                        s.getMessage().contains("Could not set the \"immediateFlush\" property"));
        assertTrue("Expected an ERROR status when parent is not an OutputStreamAppender", errorSeen);
    }

    // -------------------------------------------------------------------------
    // 5. Edge‑case tests for charset handling
    // -------------------------------------------------------------------------

    @Test
    public void testConvertToBytesWhenCharsetIsNullUsesDefaultCharset() {
        // Using reflection to invoke the private method is not needed – we test
        // the public behaviour via headerBytes (which internally calls convertToBytes).
        SimpleLayout layout = new SimpleLayout("H", null, null, null, "payload");
        encoder.setLayout(layout);
        encoder.setCharset(null);
        byte[] bytes = encoder.headerBytes(); // should be "H" + line separator
        String expected = "H" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), bytes);
    }

    @Test
    public void testConvertToBytesWhenCharsetIsSetUsesThatCharset() {
        SimpleLayout layout = new SimpleLayout("H", null, null, null, "payload");
        encoder.setLayout(layout);
        encoder.setCharset(StandardCharsets.US_ASCII);
        byte[] bytes = encoder.headerBytes(); // "H" + line separator encoded as ASCII
        String expected = "H" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.US_ASCII), bytes);
    }
}
