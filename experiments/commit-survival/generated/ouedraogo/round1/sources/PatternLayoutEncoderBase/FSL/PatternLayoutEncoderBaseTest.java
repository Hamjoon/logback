package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class PatternLayoutEncoderBaseTest {

    /**
     * Simple concrete subclass that records calls to {@code addWarn}.
     */
    private static class TestablePatternLayoutEncoderBase extends PatternLayoutEncoderBase<Object> {
        String capturedWarnMessage = null;

        @Override
        public void addWarn(String msg) {
            // capture the warning instead of delegating to the real status manager
            this.capturedWarnMessage = msg;
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // not needed for these tests
            this.capturedWarnMessage = msg;
        }
    }

    @Test
    public void defaultValues_areCorrect() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        assertNull("Pattern should be null by default", encoder.getPattern());
        assertFalse("outputPatternAsHeader should be false by default", encoder.isOutputPatternAsHeader());
        assertFalse("isOutputPatternAsPresentationHeader should reflect the default flag",
                encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void patternGetterSetter_workAsExpected() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        encoder.setPattern("myPattern");
        assertEquals("myPattern", encoder.getPattern());

        encoder.setPattern("");
        assertEquals("", encoder.getPattern());

        encoder.setPattern(null);
        assertNull(encoder.getPattern());
    }

    @Test
    public void outputPatternAsHeaderFlag_behaviour() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        encoder.setOutputPatternAsHeader(true);
        assertTrue("Flag should be true after setting to true", encoder.isOutputPatternAsHeader());
        assertTrue("Presentation flag should mirror outputPatternAsHeader", encoder.isOutputPatternAsPresentationHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse("Flag should be false after setting to false", encoder.isOutputPatternAsHeader());
        assertFalse("Presentation flag should mirror outputPatternAsHeader", encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void deprecatedSetter_setsFlag_andAddsWarning() {
        TestablePatternLayoutEncoderBase encoder = new TestablePatternLayoutEncoderBase();

        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Deprecated setter must set the underlying flag", encoder.isOutputPatternAsHeader());
        assertEquals("Deprecated setter must emit the correct warning",
                "[outputPatternAsPresentationHeader] property is deprecated. Please use [outputPatternAsHeader] option instead.",
                encoder.capturedWarnMessage);
    }

    @Test
    public void setLayout_throwsUnsupportedOperationException() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        try {
            encoder.setLayout(null);
            fail("Expected UnsupportedOperationException when calling setLayout");
        } catch (UnsupportedOperationException ex) {
            String expectedMsgStart = "one cannot set the layout of ";
            assertTrue("Exception message should start with expected text",
                    ex.getMessage().startsWith(expectedMsgStart));
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(PatternLayoutEncoderBase.class.getName()));
        }
    }

    @Test
    public void setLayout_withNonNullLayout_throwsUnsupportedOperationException() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        // Provide a minimal Layout implementation just to satisfy the method signature.
        Layout<String> dummyLayout = new Layout<String>() {
            @Override public String doLayout(String event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
        };

        try {
            encoder.setLayout(dummyLayout);
            fail("Expected UnsupportedOperationException when calling setLayout with a non‑null layout");
        } catch (UnsupportedOperationException ex) {
            // same assertions as above
            String expectedMsgStart = "one cannot set the layout of ";
            assertTrue(ex.getMessage().startsWith(expectedMsgStart));
            assertTrue(ex.getMessage().contains(PatternLayoutEncoderBase.class.getName()));
        }
    }
}
