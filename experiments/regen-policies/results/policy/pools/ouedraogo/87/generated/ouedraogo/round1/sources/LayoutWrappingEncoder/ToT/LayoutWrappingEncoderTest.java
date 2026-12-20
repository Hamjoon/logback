package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LayoutWrappingEncoder}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behaviour for {@code layout} and {@code charset}.</li>
 *   <li>Header and footer byte generation with all combinations of null / non‑null
 *       header/footer strings.</li>
 *   <li>Encoding of an event respecting the configured charset.</li>
 *   <li>Lifecycle methods {@code start()}, {@code stop()} and {@code isStarted()}.</li>
 *   <li>Propagation of the deprecated {@code immediateFlush} property to an enclosing
 *       {@link OutputStreamAppender}.</li>
 * </ul>
 *
 * No mocking frameworks are used – only concrete test doubles that implement the
 * library interfaces.
 */
public class LayoutWrappingEncoderTest {

    /**
     * Simple {@link Layout} implementation used in the tests.
     * It stores the four optional header/footer strings and returns a
     * configurable layout result for {@code doLayout}.
     */
    private static class TestLayout implements Layout<String> {

        private String fileHeader;
        private String presentationHeader;
        private String presentationFooter;
        private String fileFooter;
        private String layoutResult;

        // -----------------------------------------------------------------
        // Layout contract
        // -----------------------------------------------------------------
        @Override public String doLayout(String event) {
            return layoutResult != null ? layoutResult : event;
        }

        @Override public String getFileHeader()          { return fileHeader; }
        @Override public String getPresentationHeader() { return presentationHeader; }
        @Override public String getPresentationFooter() { return presentationFooter; }
        @Override public String getFileFooter()         { return fileFooter; }
        @Override public String getContentType()        { return null; }

        // -----------------------------------------------------------------
        // LifeCycle contract (no real start/stop logic needed for tests)
        // -----------------------------------------------------------------
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // -----------------------------------------------------------------
        // Setters used by the test cases
        // -----------------------------------------------------------------
        void setFileHeader(String s)          { this.fileHeader = s; }
        void setPresentationHeader(String s) { this.presentationHeader = s; }
        void setPresentationFooter(String s){ this.presentationFooter = s; }
        void setFileFooter(String s)          { this.fileFooter = s; }
        void setLayoutResult(String s)        { this.layoutResult = s; }
    }

    /**
     * Helper that creates a fresh encoder together with a fresh layout.
     */
    private LayoutWrappingEncoder<String> createEncoder(TestLayout layout) {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        // we do not need a real Context for the behaviours under test
        encoder.setContext(new Context() {
            @Override public String getName() { return "test"; }
            @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
            @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        });
        return encoder;
    }

    // -----------------------------------------------------------------
    // 1. Header byte generation
    // -----------------------------------------------------------------
    @Test
    public void headerBytes_allHeadersPresent_appendsBothAndLineSeparator() {
        TestLayout layout = new TestLayout();
        layout.setFileHeader("FILE_HDR");
        layout.setPresentationHeader("PRES_HDR");
        LayoutWrappingEncoder<String> enc = createEncoder(layout);

        byte[] hdr = enc.headerBytes();
        String expected = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), hdr);
    }

    @Test
    public void headerBytes_onlyFileHeader_appendsFileHeaderAndLineSeparator() {
        TestLayout layout = new TestLayout();
        layout.setFileHeader("FILE_HDR");
        layout.setPresentationHeader(null);
        LayoutWrappingEncoder<String> enc = createEncoder(layout);

        byte[] hdr = enc.headerBytes();
        String expected = "FILE_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), hdr);
    }

    @Test
    public void headerBytes_noHeaders_returnsEmptyArray() {
        TestLayout layout = new TestLayout(); // all headers null
        LayoutWrappingEncoder<String> enc = createEncoder(layout);

        byte[] hdr = enc.headerBytes();
        assertEquals(0, hdr.length);
    }

    // -----------------------------------------------------------------
    // 2. Footer byte generation
    // -----------------------------------------------------------------
    @Test
    public void footerBytes_allFootersPresent_concatenatesInCorrectOrder() {
        TestLayout layout = new TestLayout();
        layout.setPresentationFooter("PRES_FOOT");
        layout.setFileFooter("FILE_FOOT");
        LayoutWrappingEncoder<String> enc = createEncoder(layout);

        byte[] foot = enc.footerBytes();
        String expected = "PRES_FOOTFILE_FOOT";
        assertArrayEquals(expected.getBytes(), foot);
    }

    @Test
    public void footerBytes_onlyPresentationFooter_returnsOnlyThat() {
        TestLayout layout = new TestLayout();
        layout.setPresentationFooter("PRES_FOOT");
        layout.setFileFooter(null);
        LayoutWrappingEncoder<String> enc = createEncoder(layout);

        byte[] foot = enc.footerBytes();
        String expected = "PRES_FOOT";
        assertArrayEquals(expected.getBytes(), foot);
    }

    @Test
    public void footerBytes_noFooters_returnsEmptyArray() {
        TestLayout layout = new TestLayout(); // footers null
        LayoutWrappingEncoder<String> enc = createEncoder(layout);

        byte[] foot = enc.footerBytes();
        assertEquals(0, foot.length);
    }

    // -----------------------------------------------------------------
    // 3. Encoding with/without explicit charset
    // -----------------------------------------------------------------
    @Test
    public void encode_usesExplicitCharset() {
        TestLayout layout = new TestLayout();
        layout.setLayoutResult("äöüß"); // contains non‑ASCII characters
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        enc.setCharset(Charset.forName("UTF-16LE"));

        byte[] encoded = enc.encode("ignored");
        assertArrayEquals("äöüß".getBytes(Charset.forName("UTF-16LE")), encoded);
    }

    @Test
    public void encode_usesDefaultCharsetWhenNoneSpecified() {
        TestLayout layout = new TestLayout();
        layout.setLayoutResult("simple text");
        LayoutWrappingEncoder<String> enc = createEncoder(layout);
        // charset remains null

        byte[] encoded = enc.encode("ignored");
        assertArrayEquals("simple text".getBytes(), encoded);
    }

    // -----------------------------------------------------------------
    // 4. Lifecycle (start / stop / isStarted)
    // -----------------------------------------------------------------
    @Test
    public void lifecycle_startAndStopToggleStartedFlag() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        assertFalse(enc.isStarted());

        enc.start();
        assertTrue(enc.isStarted());

        enc.stop();
        assertFalse(enc.isStarted());
    }

    // -----------------------------------------------------------------
    // 5. ImmediateFlush handling
    // -----------------------------------------------------------------
    @Test
    public void start_propagatesImmediateFlushToEnclosingAppender() {
        // Create a real appender (no output needed for this test)
        OutputStreamAppender<String> appender = new OutputStreamAppender<>();
        appender.setOutputStream(new ByteArrayOutputStream());

        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setParent(appender);
        enc.setImmediateFlush(false); // deprecated property

        // Before start the appender keeps its default (true)
        assertTrue(appender.isImmediateFlush());

        enc.start(); // should propagate the false value
        assertFalse(appender.isImmediateFlush());
    }

    @Test
    public void start_withNonAppenderParentDoesNotThrow() {
        // A ContextAwareBase that is NOT an OutputStreamAppender
        ContextAwareBase bogusParent = new ContextAwareBase();
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setParent(bogusParent);
        enc.setImmediateFlush(true);

        // No exception should be thrown – the method simply logs an error.
        enc.start();
        // The encoder should still be marked as started.
        assertTrue(enc.isStarted());
    }

    // -----------------------------------------------------------------
    // 6. Getter / Setter sanity checks
    // -----------------------------------------------------------------
    @Test
    public void getterSetter_layoutAndCharset_workCorrectly() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        TestLayout layout = new TestLayout();
        Charset cs = Charset.forName("US-ASCII");

        enc.setLayout(layout);
        enc.setCharset(cs);

        assertSame(layout, enc.getLayout());
        assertSame(cs, enc.getCharset());
    }
}
