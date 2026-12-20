package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LayoutWrappingEncoderTest {

    /** Simple concrete Layout implementation used in the tests */
    private static class SimpleLayout implements Layout<String> {
        private String fileHeader;
        private String presentationHeader;
        private String presentationFooter;
        private String fileFooter;

        SimpleLayout(String fileHeader, String presentationHeader,
                     String presentationFooter, String fileFooter) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
        }

        @Override public String doLayout(String event) {
            return "layout:" + event;
        }

        @Override public String getFileHeader() { return fileHeader; }
        @Override public String getPresentationHeader() { return presentationHeader; }
        @Override public String getPresentationFooter() { return presentationFooter; }
        @Override public String getFileFooter() { return fileFooter; }
        @Override public String getContentType() { return null; }

        // ----- ContextAware & LifeCycle stubs -----
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** Encoder subclass that captures warnings and errors for verification */
    private static class TestableLayoutWrappingEncoder extends LayoutWrappingEncoder<String> {
        final List<String> warned = new ArrayList<>();
        final List<String> errored = new ArrayList<>();

        @Override
        protected void addWarn(String msg) {
            warned.add(msg);
        }

        @Override
        protected void addError(String msg) {
            errored.add(msg);
        }
    }

    private TestableLayoutWrappingEncoder encoder;
    private SimpleLayout layoutAllNull;
    private SimpleLayout layoutHeaders;
    private SimpleLayout layoutFooters;

    @Before
    public void setUp() {
        encoder = new TestableLayoutWrappingEncoder();

        // layout returning all null headers/footers
        layoutAllNull = new SimpleLayout(null, null, null, null);

        // layout with non‑null file and presentation headers
        layoutHeaders = new SimpleLayout("FILE_HDR", "PRES_HDR", null, null);

        // layout with non‑null presentation/footer and file footer
        layoutFooters = new SimpleLayout(null, null, "PRES_FTR", "FILE_FTR");
    }

    // -----------------------------------------------------------------------
    // Basic getters / setters
    // -----------------------------------------------------------------------
    @Test
    public void testLayoutGetterSetter() {
        encoder.setLayout(layoutAllNull);
        assertSame(layoutAllNull, encoder.getLayout());
    }

    @Test
    public void testCharsetGetterSetter() {
        Charset cs = StandardCharsets.UTF_8;
        encoder.setCharset(cs);
        assertEquals(cs, encoder.getCharset());
    }

    // -----------------------------------------------------------------------
    // Header bytes generation
    // -----------------------------------------------------------------------
    @Test
    public void headerBytesReturnsNullWhenLayoutIsNull() {
        encoder.setLayout(null);
        assertNull(encoder.headerBytes());
    }

    @Test
    public void headerBytesWithAllNullHeadersProducesEmptyArray() {
        encoder.setLayout(layoutAllNull);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] bytes = encoder.headerBytes();
        assertNotNull(bytes);
        assertEquals(0, bytes.length);
    }

    @Test
    public void headerBytesAppendsLineSeparatorWhenHeadersPresent() {
        encoder.setLayout(layoutHeaders);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] bytes = encoder.headerBytes();

        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void headerBytesHandlesOnlyOneHeader() {
        // Only file header, presentation header is null
        SimpleLayout onlyFileHeader = new SimpleLayout("ONLY_FILE", null, null, null);
        encoder.setLayout(onlyFileHeader);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] bytes = encoder.headerBytes();

        String expected = "ONLY_FILE" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), bytes);
    }

    // -----------------------------------------------------------------------
    // Footer bytes generation
    // -----------------------------------------------------------------------
    @Test
    public void footerBytesReturnsNullWhenLayoutIsNull() {
        encoder.setLayout(null);
        assertNull(encoder.footerBytes());
    }

    @Test
    public void footerBytesWithAllNullFootersProducesEmptyArray() {
        encoder.setLayout(layoutAllNull);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] bytes = encoder.footerBytes();
        assertNotNull(bytes);
        assertEquals(0, bytes.length);
    }

    @Test
    public void footerBytesConcatenatesFootersWithoutSeparator() {
        encoder.setLayout(layoutFooters);
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] bytes = encoder.footerBytes();

        String expected = "PRES_FTRFILE_FTR";
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), bytes);
    }

    // -----------------------------------------------------------------------
    // Encode method
    // -----------------------------------------------------------------------
    @Test
    public void encodeUsesDefaultCharsetWhenNoneSet() {
        encoder.setLayout(layoutAllNull);
        encoder.setCharset(null); // explicitly null
        String event = "myEvent";
        byte[] bytes = encoder.encode(event);
        assertArrayEquals(("layout:" + event).getBytes(), bytes);
    }

    @Test
    public void encodeRespectsExplicitCharset() {
        encoder.setLayout(layoutAllNull);
        encoder.setCharset(StandardCharsets.UTF_8);
        String event = "áéíóú"; // contains non‑ASCII characters
        byte[] bytes = encoder.encode(event);
        assertArrayEquals(("layout:" + event).getBytes(StandardCharsets.UTF_8), bytes);
    }

    // -----------------------------------------------------------------------
    // ImmediateFlush handling
    // -----------------------------------------------------------------------
    @Test
    public void setImmediateFlushRecordsWarningsAndKeepsValue() {
        encoder.setImmediateFlush(true);
        assertThat(encoder.warned, hasSize(2));
        assertThat(encoder.warned.get(0), containsString("immediateFlush"));
        assertThat(encoder.warned.get(1), containsString("move \"immediateFlush\""));
        // internal field is set (reflected via start logic)
    }

    @Test
    public void startPropagatesImmediateFlushToParentAppender() {
        encoder.setImmediateFlush(false);
        OutputStreamAppender<String> parentAppender = new OutputStreamAppender<>();
        // parent default is true; we will verify that encoder.start() changes it
        assertTrue(parentAppender.isImmediateFlush());

        encoder.setParent(parentAppender);
        encoder.start();

        assertFalse(parentAppender.isImmediateFlush());
        // also verify that a warning about setting the property was logged
        assertThat(encoder.warned, hasItem(containsString("Setting the \"immediateFlush\" property of the enclosing appender")));
    }

    @Test
    public void startLogsErrorWhenParentIsNotOutputStreamAppender() {
        // a dummy ContextAware that is NOT an OutputStreamAppender
        ContextAware dummyParent = new ContextAware() {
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

        encoder.setImmediateFlush(true);
        encoder.setParent(dummyParent);
        encoder.start();

        assertThat(encoder.errored, hasItem(containsString("Could not set the \"immediateFlush\" property of the enclosing appender")));
    }

    // -----------------------------------------------------------------------
    // Lifecycle tests
    // -----------------------------------------------------------------------
    @Test
    public void isStartedReflectsLifecycleChanges() {
        assertFalse(encoder.isStarted());
        encoder.start();
        assertTrue(encoder.isStarted());
        encoder.stop();
        assertFalse(encoder.isStarted());
    }
}
