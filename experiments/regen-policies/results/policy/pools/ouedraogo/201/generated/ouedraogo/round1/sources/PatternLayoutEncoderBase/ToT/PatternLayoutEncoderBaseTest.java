package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBaseTest {

    /**
     * Simple concrete implementation of {@link Layout} used only for the
     * {@code setLayout} test. All methods are no‑ops because the test does not
     * depend on any layout behaviour.
     */
    private static class DummyLayout implements Layout<String> {
        @Override public String doLayout(String event) { return null; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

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
        @Override public boolean isStarted() { return false; }
    }

    /**
     * Sub‑class of {@link PatternLayoutEncoderBase} that records the last warning
     * message passed to {@code addWarn}.  This allows us to verify that the
     * deprecated setter logs the expected warning without needing a full
     * {@link ch.qos.logback.core.Context} implementation.
     */
    private static class TestablePatternLayoutEncoderBase extends PatternLayoutEncoderBase<String> {
        private String lastWarnMessage;

        @Override
        public void addWarn(String msg) {
            this.lastWarnMessage = msg;
        }

        public String getLastWarnMessage() {
            return lastWarnMessage;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for pattern getter / setter                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPatternGetterSetter_NullAndEmpty() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        // default is null
        assertNull("Pattern should be null before being set", encoder.getPattern());

        // set to a non‑empty value
        encoder.setPattern("%msg%n");
        assertEquals("%msg%n", encoder.getPattern());

        // set to empty string
        encoder.setPattern("");
        assertEquals("", encoder.getPattern());

        // set to null again
        encoder.setPattern(null);
        assertNull(encoder.getPattern());
    }

    @Test
    public void testPatternGetterSetter_ObjectIdentity() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        String pattern = new String("%date %msg%n"); // distinct object
        encoder.setPattern(pattern);
        // The getter should return the exact same object (no copy)
        assertSame("Getter should return the same object that was set", pattern, encoder.getPattern());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for outputPatternAsHeader flag and its aliases                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testOutputPatternAsHeader_DefaultAndSetter() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        // default value is false
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // change to true
        encoder.setOutputPatternAsHeader(true);
        assertTrue("Flag should be true after setter", encoder.isOutputPatternAsHeader());

        // change back to false
        encoder.setOutputPatternAsHeader(false);
        assertFalse("Flag should be false after resetting", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testOutputPatternAsPresentationHeader_AliasBehaviour() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        // Both getters should reflect the same internal field
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsPresentationHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void testDeprecatedSetOutputPatternAsPresentationHeader_WarnsAndSetsFlag() {
        TestablePatternLayoutEncoderBase encoder = new TestablePatternLayoutEncoderBase();

        // Ensure initial state is false and no warning yet
        assertFalse(encoder.isOutputPatternAsHeader());
        assertNull(encoder.getLastWarnMessage());

        // Call deprecated setter
        encoder.setOutputPatternAsPresentationHeader(true);

        // The flag must have been updated
        assertTrue("Deprecated setter must update outputPatternAsHeader", encoder.isOutputPatternAsHeader());

        // The warning message must have been recorded
        String expectedWarn = "[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.";
        assertEquals("Deprecated setter should emit correct warning", expectedWarn, encoder.getLastWarnMessage());

        // Changing it back via the same method should also work
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader());
        // Warning should be overwritten with the same text (last call)
        assertEquals(expectedWarn, encoder.getLastWarnMessage());
    }

    /* --------------------------------------------------------------------- */
    /*  Test that setLayout is deliberately unsupported                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetLayout_ThrowsUnsupportedOperationException() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        DummyLayout dummyLayout = new DummyLayout();

        try {
            encoder.setLayout(dummyLayout);
            fail("Expected UnsupportedOperationException when calling setLayout");
        } catch (UnsupportedOperationException ex) {
            // Verify that the exception message mentions the class name
            String expectedStart = "one cannot set the layout of ";
            assertTrue("Exception message should start with expected text",
                    ex.getMessage().startsWith(expectedStart));
            assertTrue("Exception message should contain class name",
                    ex.getMessage().contains(PatternLayoutEncoderBase.class.getName()));
        }
    }
}
