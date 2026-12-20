package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class PatternLayoutEncoderBaseTest {

    /**
     * Helper method to create a fresh instance of the class under test.
     */
    private PatternLayoutEncoderBase<Object> createEncoder() {
        return new PatternLayoutEncoderBase<>();
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for pattern getter / setter                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultPatternIsNull() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        assertNull("Pattern should be null before it is set", encoder.getPattern());
    }

    @Test
    public void testSetAndGetPattern() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        String pattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        encoder.setPattern(pattern);
        assertEquals("Getter should return the pattern that was set", pattern, encoder.getPattern());
    }

    @Test
    public void testSetPatternToEmptyString() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        encoder.setPattern("");
        assertEquals("Empty string pattern should be stored as‑is", "", encoder.getPattern());
    }

    @Test
    public void testSetPatternToNull() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        encoder.setPattern(null);
        assertNull("Setting pattern to null should result in a null value", encoder.getPattern());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for outputPatternAsHeader flag                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testOutputPatternAsHeaderDefaultIsFalse() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        assertFalse("outputPatternAsHeader should be false by default", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testSetOutputPatternAsHeaderTrue() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        encoder.setOutputPatternAsHeader(true);
        assertTrue("Flag should be true after setOutputPatternAsHeader(true)", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testSetOutputPatternAsHeaderFalse() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        // first set true, then false to ensure the change is effective
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsHeader(false);
        assertFalse("Flag should be false after setOutputPatternAsHeader(false)", encoder.isOutputPatternAsHeader());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for presentation‑header flag (deprecated API)                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsOutputPatternAsPresentationHeaderReflectsFlag() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        // default false
        assertFalse(encoder.isOutputPatternAsPresentationHeader());

        // change via the non‑deprecated setter
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader());

        // change via the deprecated setter
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void testSetOutputPatternAsPresentationHeaderSetsFlag() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Deprecated setter must set the same internal flag",
                encoder.isOutputPatternAsHeader());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for setLayout – should always throw UnsupportedOperationException */
    /* --------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testSetLayoutThrowsUnsupportedOperationException() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        // Passing null is sufficient – the method throws before any usage.
        encoder.setLayout(null);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetLayoutWithDummyLayoutThrowsUnsupportedOperationException() {
        PatternLayoutEncoderBase<Object> encoder = createEncoder();
        // Provide a minimal Layout implementation to ensure the method does not depend on the argument.
        Layout<Object> dummyLayout = new Layout<Object>() {
            @Override public String doLayout(Object event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
            @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        };
        encoder.setLayout(dummyLayout);
    }
}
