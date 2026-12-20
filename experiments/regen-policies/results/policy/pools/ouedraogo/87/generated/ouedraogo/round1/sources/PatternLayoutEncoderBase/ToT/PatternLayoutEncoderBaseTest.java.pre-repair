package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.encoder.EncoderBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link PatternLayoutEncoderBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>default field values</li>
 *   <li>getter / setter contracts for {@code pattern}</li>
 *   <li>getter / setter contracts for {@code outputPatternAsHeader}</li>
 *   <li>behaviour of the deprecated {@code setOutputPatternAsPresentationHeader} method,
 *       including the warning message emitted via {@code addWarn}</li>
 *   <li>the {@code isOutputPatternAsPresentationHeader} shortcut</li>
 *   <li>the {@code setLayout(Layout)} method that must throw {@code UnsupportedOperationException}</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source
 * or in the listed dependency signatures are used – no additional library APIs,
 * no mocking of Logback interfaces and no subclassing of abstract Logback types.
 */
public class PatternLayoutEncoderBaseTest {

    /**
     * A concrete subclass that records warning messages emitted through
     * {@link ContextAwareBase#addWarn(String)}.  This allows us to verify that the
     * deprecated method logs the expected warning without needing a full Logback
     * {@link Context} implementation.
     */
    private static class RecordingPatternLayoutEncoderBase<E> extends PatternLayoutEncoderBase<E> {
        private final List<String> warnedMessages = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnedMessages.add(msg);
        }

        public List<String> getWarnedMessages() {
            return warnedMessages;
        }
    }

    // -------------------------------------------------------------------------
    // 1. Default state tests
    // -------------------------------------------------------------------------

    @Test
    public void defaultValues_areAsDocumented() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();

        // pattern defaults to null
        assertNull("Default pattern should be null", encoder.getPattern());

        // outputPatternAsHeader defaults to false
        assertFalse("outputPatternAsHeader should be false by default", encoder.isOutputPatternAsHeader());

        // the presentation‑header shortcut mirrors the same field
        assertFalse("isOutputPatternAsPresentationHeader should reflect default false",
                encoder.isOutputPatternAsPresentationHeader());
    }

    // -------------------------------------------------------------------------
    // 2. Pattern getter / setter
    // -------------------------------------------------------------------------

    @Test
    public void setPattern_updatesInternalState() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        // typical non‑null pattern
        String pattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n";
        encoder.setPattern(pattern);
        assertEquals("Getter should return the pattern set via setter", pattern, encoder.getPattern());

        // edge case: set to null (allowed – just clears the field)
        encoder.setPattern(null);
        assertNull("Getter should return null after setting pattern to null", encoder.getPattern());
    }

    // -------------------------------------------------------------------------
    // 3. outputPatternAsHeader getter / setter
    // -------------------------------------------------------------------------

    @Test
    public void setOutputPatternAsHeader_changesFlag() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();

        // turn on
        encoder.setOutputPatternAsHeader(true);
        assertTrue("Flag should be true after setting to true", encoder.isOutputPatternAsHeader());
        assertTrue("Presentation shortcut must reflect true", encoder.isOutputPatternAsPresentationHeader());

        // turn off again
        encoder.setOutputPatternAsHeader(false);
        assertFalse("Flag should be false after setting to false", encoder.isOutputPatternAsHeader());
        assertFalse("Presentation shortcut must reflect false", encoder.isOutputPatternAsPresentationHeader());
    }

    // -------------------------------------------------------------------------
    // 4. Deprecated presentation‑header setter
    // -------------------------------------------------------------------------

    @Test
    public void deprecatedSetter_logsWarning_andUpdatesFlag() {
        RecordingPatternLayoutEncoderBase<Object> encoder = new RecordingPatternLayoutEncoderBase<>();

        // Ensure initial state is false
        assertFalse(encoder.isOutputPatternAsHeader());

        // Call deprecated method with true
        encoder.setOutputPatternAsPresentationHeader(true);

        // 4.1 – warning must have been recorded
        List<String> warnings = encoder.getWarnedMessages();
        assertEquals("Exactly one warning should be emitted", 1, warnings.size());
        assertThat("Warning message must contain the deprecated property name",
                warnings.get(0), org.hamcrest.Matchers.containsString("[outputPatternAsPresentationHeader]"));

        // 4.2 – internal flag must have been updated
        assertTrue("Flag should be true after deprecated setter call", encoder.isOutputPatternAsHeader());
        assertTrue("Presentation shortcut must also be true", encoder.isOutputPatternAsPresentationHeader());

        // call again with false and verify both flag and warning
        encoder.setOutputPatternAsPresentationHeader(false);
        assertEquals("Two warnings should now be recorded", 2, encoder.getWarnedMessages().size());
        assertFalse("Flag should be false after second call", encoder.isOutputPatternAsHeader());
    }

    // -------------------------------------------------------------------------
    // 5. setLayout must reject any Layout
    // -------------------------------------------------------------------------

    @Test(expected = UnsupportedOperationException.class)
    public void setLayout_throwsUnsupportedOperationException() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();

        // Create a minimal Layout implementation – we are allowed to instantiate a concrete
        // class because Layout is an interface; we can use an anonymous class.
        Layout<Object> dummyLayout = new Layout<Object>() {
            @Override public String doLayout(Object event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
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

        // The method under test – should throw
        encoder.setLayout(dummyLayout);
    }

    // -------------------------------------------------------------------------
    // 6. Interaction between the two setters (non‑deprecated and deprecated)
    // -------------------------------------------------------------------------

    @Test
    public void settingBothProperties_keepsConsistentState() {
        RecordingPatternLayoutEncoderBase<Object> encoder = new RecordingPatternLayoutEncoderBase<>();

        // 6.1 – set via modern API
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader());
        assertTrue(encoder.isOutputPatternAsPresentationHeader());

        // 6.2 – now use the deprecated API to flip the flag back
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader());
        assertFalse(encoder.isOutputPatternAsPresentationHeader());

        // Verify that two warnings have been recorded (one per deprecated call)
        assertEquals("Two warnings expected from two deprecated calls", 2, encoder.getWarnedMessages().size());
    }
}
