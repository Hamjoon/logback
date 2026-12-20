package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PatternLayoutEncoderBaseTest {

    /**
     * Simple concrete subclass that exposes {@link #addWarn(String)} so we can
     * capture warning messages emitted by the deprecated setter.
     */
    private static class TestablePatternLayoutEncoder extends PatternLayoutEncoderBase<Object> {
        String lastWarnMessage = null;

        @Override
        public void addWarn(String msg) {
            this.lastWarnMessage = msg;
        }

        public String getLastWarnMessage() {
            return lastWarnMessage;
        }
    }

    /**
     * Minimal {@link Layout} implementation used only for the
     * {@code setLayout} exception test.
     */
    private static class DummyLayout implements Layout<Object> {

        @Override public String doLayout(Object event) { return null; }

        @Override public String getFileHeader() { return null; }

        @Override public String getPresentationHeader() { return null; }

        @Override public String getPresentationFooter() { return null; }

        @Override public String getFileFooter() { return null; }

        @Override public String getContentType() { return null; }

        // LifeCycle methods
        @Override public void start() { }

        @Override public void stop() { }

        @Override public boolean isStarted() { return false; }

        // ContextAware methods – no‑op implementations are sufficient
        @Override public void setContext(Context context) { }

        @Override public Context getContext() { return null; }

        @Override public void addStatus(Status status) { }

        @Override public void addInfo(String msg) { }

        @Override public void addInfo(String msg, Throwable ex) { }

        @Override public void addWarn(String msg) { }

        @Override public void addWarn(String msg, Throwable ex) { }

        @Override public void addError(String msg) { }

        @Override public void addError(String msg, Throwable ex) { }
    }

    @Test
    public void testPatternGetterSetter() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();
        // default is null
        assertNull("Pattern should be null before being set", encoder.getPattern());

        String pattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n";
        encoder.setPattern(pattern);
        assertEquals("Pattern getter should return the value set via setter", pattern, encoder.getPattern());

        // also test setting to empty string and null again
        encoder.setPattern("");
        assertEquals("Pattern should accept empty string", "", encoder.getPattern());

        encoder.setPattern(null);
        assertNull("Pattern should accept null", encoder.getPattern());
    }

    @Test
    public void testOutputPatternAsHeaderFlag() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();

        // default value is false
        assertFalse("outputPatternAsHeader should be false by default", encoder.isOutputPatternAsHeader());
        assertFalse("outputPatternAsPresentationHeader should mirror default false", encoder.isOutputPatternAsPresentationHeader());

        // set true via the normal setter
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setter", encoder.isOutputPatternAsHeader());
        assertTrue("outputPatternAsPresentationHeader should mirror the flag", encoder.isOutputPatternAsPresentationHeader());

        // set false again
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after resetting", encoder.isOutputPatternAsHeader());
        assertFalse("outputPatternAsPresentationHeader should mirror the flag after resetting", encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void testDeprecatedSetterAddsWarningAndSetsFlag() {
        TestablePatternLayoutEncoder encoder = new TestablePatternLayoutEncoder();

        // Ensure no warning has been recorded yet
        assertNull("No warning should be recorded before calling deprecated setter", encoder.getLastWarnMessage());

        // Call the deprecated method
        encoder.setOutputPatternAsPresentationHeader(true);

        // Verify that the warning message was recorded
        assertNotNull("A warning should have been recorded", encoder.getLastWarnMessage());
        assertThat(encoder.getLastWarnMessage(),
                both(containsString("[outputPatternAsPresentationHeader]"))
                .and(containsString("deprecated"))
                .and(containsString("[outputPatternAsHeader]")));

        // Verify that the flag has been set to true
        assertTrue("The flag should be true after deprecated setter", encoder.isOutputPatternAsHeader());
        assertTrue("Presentation header flag should also be true", encoder.isOutputPatternAsPresentationHeader());

        // Reset via the modern setter and verify the flag updates
        encoder.setOutputPatternAsHeader(false);
        assertFalse("Flag should be false after modern setter", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testSetLayoutThrowsUnsupportedOperationException() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();
        Layout<Object> dummyLayout = new DummyLayout();

        try {
            encoder.setLayout(dummyLayout);
            fail("Expected UnsupportedOperationException when calling setLayout");
        } catch (UnsupportedOperationException ex) {
            // Verify that the message contains the fully‑qualified class name
            String expectedClassName = PatternLayoutEncoderBase.class.getName();
            assertThat("Exception message should contain class name",
                    ex.getMessage(), containsString(expectedClassName));
        }
    }
}
