package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBaseTest {

    /**
     * Simple {@link Layout} implementation used only for exercising the
     * {@code setLayout} method of {@link PatternLayoutEncoderBase}.  The
     * implementation delegates all {@link ContextAware} calls to an internal
     * {@link ContextAwareBase} instance and otherwise returns {@code null}
     * or does nothing – the behaviour of the layout is irrelevant because
     * {@code setLayout} is expected to throw an exception.
     */
    private static class DummyLayout implements Layout<String> {

        private final ContextAwareBase ca = new ContextAwareBase();

        @Override
        public String doLayout(String event) {
            return event;
        }

        @Override
        public String getFileHeader() {
            return null;
        }

        @Override
        public String getPresentationHeader() {
            return null;
        }

        @Override
        public String getPresentationFooter() {
            return null;
        }

        @Override
        public String getFileFooter() {
            return null;
        }

        @Override
        public String getContentType() {
            return null;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        // ----- ContextAware delegation ------------------------------------
        @Override
        public void setContext(Context context) {
            ca.setContext(context);
        }

        @Override
        public Context getContext() {
            return ca.getContext();
        }

        @Override
        public void addStatus(Status status) {
            ca.addStatus(status);
        }

        @Override
        public void addInfo(String msg) {
            ca.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            ca.addInfo(msg, ex);
        }

        @Override
        public void addWarn(String msg) {
            ca.addWarn(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            ca.addWarn(msg, ex);
        }

        @Override
        public void addError(String msg) {
            ca.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            ca.addError(msg, ex);
        }
    }

    // -----------------------------------------------------------------
    //  Tests for pattern handling
    // -----------------------------------------------------------------
    @Test
    public void testPatternDefaultIsNull() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        assertNull("Pattern should be null before being set", encoder.getPattern());
    }

    @Test
    public void testSetAndGetPattern() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        String pattern = "%d %-5level %msg%n";
        encoder.setPattern(pattern);
        assertEquals("Getter should return the pattern that was set", pattern, encoder.getPattern());

        // change to another value and verify again
        String anotherPattern = "%logger - %msg";
        encoder.setPattern(anotherPattern);
        assertEquals("Getter should reflect the most recent pattern", anotherPattern, encoder.getPattern());
    }

    @Test
    public void testSetPatternToNull() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        encoder.setPattern("%msg");
        encoder.setPattern(null);
        assertNull("Pattern should become null after setting null", encoder.getPattern());
    }

    // -----------------------------------------------------------------
    //  Tests for outputPatternAsHeader flag (current and deprecated API)
    // -----------------------------------------------------------------
    @Test
    public void testOutputPatternAsHeaderDefault() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        assertFalse("outputPatternAsHeader should be false by default", encoder.isOutputPatternAsHeader());
        assertFalse("isOutputPatternAsPresentationHeader should mirror the default", encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void testSetOutputPatternAsHeader() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        encoder.setOutputPatternAsHeader(true);
        assertTrue("Flag should be true after setting to true", encoder.isOutputPatternAsHeader());
        assertTrue("Presentation header flag should mirror the same value", encoder.isOutputPatternAsPresentationHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse("Flag should be false after setting to false", encoder.isOutputPatternAsHeader());
        assertFalse("Presentation header flag should mirror the same value", encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void testDeprecatedSetterUpdatesFlag() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        // use the deprecated method – it should simply delegate to the same field
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Deprecated setter must set outputPatternAsHeader to true", encoder.isOutputPatternAsHeader());
        assertTrue("Presentation header view must reflect the new value", encoder.isOutputPatternAsPresentationHeader());

        // reset using the current API and verify both views stay consistent
        encoder.setOutputPatternAsHeader(false);
        assertFalse("Current setter must change the flag to false", encoder.isOutputPatternAsHeader());
        assertFalse("Presentation header view must stay consistent", encoder.isOutputPatternAsPresentationHeader());
    }

    // -----------------------------------------------------------------
    //  Test that setLayout is unsupported
    // -----------------------------------------------------------------
    @Test(expected = UnsupportedOperationException.class)
    public void testSetLayoutThrowsUnsupportedOperationException() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        DummyLayout dummyLayout = new DummyLayout();
        // The implementation deliberately throws – the test succeeds if the
        // exception propagates.
        encoder.setLayout(dummyLayout);
    }
}
