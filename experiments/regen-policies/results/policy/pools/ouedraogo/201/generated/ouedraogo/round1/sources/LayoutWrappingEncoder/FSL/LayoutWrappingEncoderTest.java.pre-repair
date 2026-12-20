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

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class LayoutWrappingEncoderTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Very small {@link Layout} implementation that allows us to control the
     * header/footer strings returned by the layout as well as the result of
     * {@link #doLayout(Object)}.
     */
    private static class SimpleStringLayout extends ContextAwareBase implements Layout<String> {

        private final String fileHeader;
        private final String presentationHeader;
        private final String presentationFooter;
        private final String fileFooter;
        private boolean started = false;

        SimpleStringLayout(String fileHeader,
                           String presentationHeader,
                           String presentationFooter,
                           String fileFooter) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
        }

        @Override
        public String doLayout(String event) {
            // For testing we simply return the event string unchanged.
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
     * Minimal {@link OutputStreamAppender} that does not write anywhere.
     * It only exists so that we can observe the {@code immediateFlush}
     * property after {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}
     * and {@link LayoutWrappingEncoder#start()} are invoked.
     */
    private static class DummyOutputStreamAppender<E> extends OutputStreamAppender<E> {
        // No extra behaviour required for the tests.
    }

    /**
     * Simple {@link ContextAware} implementation that records the messages
     * passed to {@code addError}/{@code addWarn}/{@code addInfo}.
     */
    private static class DummyContextAware extends ContextAwareBase {
        // No extra behaviour needed; we will inspect the StatusManager.
    }

    /* --------------------------------------------------------------------- */
    /* Tests for getter / setter                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLayoutGetterSetter() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        assertNull("Layout should be null initially", encoder.getLayout());

        SimpleStringLayout layout = new SimpleStringLayout(null, null, null, null);
        encoder.setLayout(layout);
        assertSame("Layout getter should return the one that was set", layout, encoder.getLayout());
    }

    @Test
    public void testCharsetGetterSetter() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        assertNull("Charset should be null initially (system default)", encoder.getCharset());

        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        assertEquals("Charset getter should return the value that was set", utf8, encoder.getCharset());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for headerBytes() and footerBytes()                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHeaderBytesWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull("headerBytes should return null when layout is null", encoder.headerBytes());
    }

    @Test
    public void testFooterBytesWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        assertNull("footerBytes should return null when layout is null", encoder.footerBytes());
    }

    @Test
    public void testHeaderBytes_WithVariousHeaders() {
        // 1) No headers at all
        SimpleStringLayout layout0 = new SimpleStringLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder0 = new LayoutWrappingEncoder<>();
        encoder0.setLayout(layout0);
        byte[] hdr0 = encoder0.headerBytes();
        assertNotNull(hdr0);
        assertEquals("When both headers are null the result should be an empty byte array",
                0, hdr0.length);

        // 2) Only file header
        SimpleStringLayout layout1 = new SimpleStringLayout("FILE_HDR", null, null, null);
        LayoutWrappingEncoder<String> encoder1 = new LayoutWrappingEncoder<>();
        encoder1.setLayout(layout1);
        byte[] hdr1 = encoder1.headerBytes();
        String expected1 = "FILE_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected1.getBytes(), hdr1);

        // 3) Only presentation header
        SimpleStringLayout layout2 = new SimpleStringLayout(null, "PRES_HDR", null, null);
        LayoutWrappingEncoder<String> encoder2 = new LayoutWrappingEncoder<>();
        encoder2.setLayout(layout2);
        byte[] hdr2 = encoder2.headerBytes();
        String expected2 = "PRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected2.getBytes(), hdr2);

        // 4) Both headers present
        SimpleStringLayout layout3 = new SimpleStringLayout("FILE_HDR", "PRES_HDR", null, null);
        LayoutWrappingEncoder<String> encoder3 = new LayoutWrappingEncoder<>();
        encoder3.setLayout(layout3);
        byte[] hdr3 = encoder3.headerBytes();
        String expected3 = "FILE_HDRPRES_HDR" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected3.getBytes(), hdr3);
    }

    @Test
    public void testFooterBytes_WithVariousFooters() {
        // 1) No footers
        SimpleStringLayout layout0 = new SimpleStringLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder0 = new LayoutWrappingEncoder<>();
        encoder0.setLayout(layout0);
        byte[] ftr0 = encoder0.footerBytes();
        assertNotNull(ftr0);
        assertEquals(0, ftr0.length);

        // 2) Only presentation footer
        SimpleStringLayout layout1 = new SimpleStringLayout(null, null, "PRES_FTR", null);
        LayoutWrappingEncoder<String> encoder1 = new LayoutWrappingEncoder<>();
        encoder1.setLayout(layout1);
        byte[] ftr1 = encoder1.footerBytes();
        assertArrayEquals("PRES_FTR".getBytes(), ftr1);

        // 3) Only file footer
        SimpleStringLayout layout2 = new SimpleStringLayout(null, null, null, "FILE_FTR");
        LayoutWrappingEncoder<String> encoder2 = new LayoutWrappingEncoder<>();
        encoder2.setLayout(layout2);
        byte[] ftr2 = encoder2.footerBytes();
        assertArrayEquals("FILE_FTR".getBytes(), ftr2);

        // 4) Both footers present (presentation first, then file)
        SimpleStringLayout layout3 = new SimpleStringLayout(null, null, "PRES_FTR", "FILE_FTR");
        LayoutWrappingEncoder<String> encoder3 = new LayoutWrappingEncoder<>();
        encoder3.setLayout(layout3);
        byte[] ftr3 = encoder3.footerBytes();
        assertArrayEquals("PRES_FTRFILE_FTR".getBytes(), ftr3);
    }

    @Test
    public void testHeaderAndFooterBytesRespectCharset() {
        Charset charset = StandardCharsets.UTF_16LE;
        SimpleStringLayout layout = new SimpleStringLayout("H", "P", "F", "F2");
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        encoder.setCharset(charset);

        // Header: H + P + line separator
        byte[] header = encoder.headerBytes();
        String expectedHeader = "HP" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expectedHeader.getBytes(charset), header);

        // Footer: F + F2
        byte[] footer = encoder.footerBytes();
        String expectedFooter = "FF2";
        assertArrayEquals(expectedFooter.getBytes(charset), footer);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for encode()                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEncodeUsesLayoutAndCharset() {
        SimpleStringLayout layout = new SimpleStringLayout(null, null, null, null);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        encoder.setCharset(StandardCharsets.US_ASCII);

        String event = "TestEvent123";
        byte[] encoded = encoder.encode(event);
        assertArrayEquals(event.getBytes(StandardCharsets.US_ASCII), encoded);
    }

    @Test(expected = NullPointerException.class)
    public void testEncodeThrowsWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(null);
        // According to the implementation, a NPE will be thrown when
        // layout.doLayout(event) is invoked.
        encoder.encode("anything");
    }

    /* --------------------------------------------------------------------- */
    /* Tests for lifecycle (start/stop/isStarted)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLifecycleMethods() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        assertFalse("Initially not started", encoder.isStarted());

        encoder.start();
        assertTrue("Should be started after start()", encoder.isStarted());

        encoder.stop();
        assertFalse("Should be not started after stop()", encoder.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for immediateFlush handling                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testImmediateFlushPropagatesToParentAppender() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setImmediateFlush(true);

        DummyOutputStreamAppender<String> parentAppender = new DummyOutputStreamAppender<>();
        // parent must be a ContextAware; OutputStreamAppender already extends ContextAwareBase
        encoder.setParent(parentAppender);

        // Before start, parent should have default immediateFlush = true (as per OutputStreamAppender default)
        // We only verify that after start the value matches what we set.
        encoder.start();

        assertTrue("Parent appender should have immediateFlush set to true", parentAppender.isImmediateFlush());

        // Verify that a warning was added to the encoder's status manager
        StatusManager sm = encoder.getStatusManager();
        List<Status> warnings = sm.getCopyOfStatusList();
        boolean found = warnings.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("immediateFlush"));
        assertTrue("A warning about immediateFlush should have been logged", found);
    }

    @Test
    public void testImmediateFlushWhenParentIsNotAppenderAddsError() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setImmediateFlush(false);
        DummyContextAware dummyParent = new DummyContextAware();
        encoder.setParent(dummyParent);

        encoder.start();

        // The encoder should still be started
        assertTrue(encoder.isStarted());

        // Verify that an error was logged inside the encoder's status manager
        StatusManager sm = encoder.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        boolean found = errors.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Could not set the \"immediateFlush\""));
        assertTrue("An error about unable to set immediateFlush should have been logged", found);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for setParent (basic)                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetParentStoresReference() {
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        DummyContextAware dummy = new DummyContextAware();
        encoder.setParent(dummy);
        // No public getter, but we can indirectly verify that start() uses it.
        // The previous test already exercised this path, so here we just ensure no exception.
        encoder.start(); // should not throw
        assertTrue(encoder.isStarted());
    }
}
