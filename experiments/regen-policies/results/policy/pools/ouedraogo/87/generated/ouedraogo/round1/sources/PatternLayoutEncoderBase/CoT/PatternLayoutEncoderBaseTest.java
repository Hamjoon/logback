package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class PatternLayoutEncoderBaseTest {

    /**
     * A very small concrete Layout implementation used only for the
     * {@code setLayout} exception test.  All methods return harmless defaults.
     */
    private static class DummyLayout implements Layout<String> {
        @Override public String doLayout(String event) { return ""; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        // LifeCycle
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }

        // ContextAware
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Verify default state of a freshly‑created encoder                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDefaultValues() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        assertNull("Pattern should be null by default", encoder.getPattern());
        assertFalse("outputPatternAsHeader should be false by default",
                encoder.isOutputPatternAsHeader());
        assertFalse("outputPatternAsPresentationHeader should be false by default",
                encoder.isOutputPatternAsPresentationHeader());
    }

    /* --------------------------------------------------------------------- */
    /*  2.  Simple getter / setter for the pattern string                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetAndGetPattern() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        encoder.setPattern("%d %-5level %logger - %msg%n");
        assertEquals("%d %-5level %logger - %msg%n", encoder.getPattern());
    }

    @Test
    public void testSetPatternToNull() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        encoder.setPattern(null);
        assertNull(encoder.getPattern());
    }

    @Test
    public void testSetPatternToEmptyString() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        encoder.setPattern("");
        assertEquals("", encoder.getPattern());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  outputPatternAsHeader flag handling                              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetOutputPatternAsHeaderTrue() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader());
        assertTrue(encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void testSetOutputPatternAsHeaderFalse() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        // first set true, then false – ensures the flag really changes
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader());
        assertFalse(encoder.isOutputPatternAsPresentationHeader());
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Deprecated setter – should set the same flag                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDeprecatedSetterSetsFlag() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader());
        assertTrue(encoder.isOutputPatternAsPresentationHeader());

        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader());
        assertFalse(encoder.isOutputPatternAsPresentationHeader());
    }

    /* --------------------------------------------------------------------- */
    /*  5.  setLayout must throw UnsupportedOperationException              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetLayoutThrowsException() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        Layout<String> dummy = new DummyLayout();

        try {
            encoder.setLayout(dummy);
            fail("Expected UnsupportedOperationException when calling setLayout");
        } catch (UnsupportedOperationException ex) {
            // Verify that the message contains the class name as required
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(PatternLayoutEncoderBase.class.getName()));
        }
    }
}
