package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link PatternLayoutEncoderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for the {@code pattern} property (including {@code null} and empty values).</li>
 *   <li>Default and mutated state of the {@code outputPatternAsHeader} flag.</li>
 *   <li>Behaviour of the deprecated {@code setOutputPatternAsPresentationHeader} method.</li>
 *   <li>Verification that {@code setLayout(Layout)} always throws {@link UnsupportedOperationException}
 *       with the expected message.</li>
 * </ul>
 *
 * No external mocking frameworks are used – only concrete classes supplied by the
 * Logback API (or tiny test‑only implementations) are instantiated.
 */
public class PatternLayoutEncoderBaseTest {

    /**
     * A minimal {@link Layout} implementation used only to exercise {@code setLayout}.
     * It extends {@link ContextAwareBase} so that all {@code ContextAware} methods are
     * already provided. All layout‑specific methods return harmless defaults.
     */
    private static class DummyLayout extends ContextAwareBase implements Layout<String> {

        private boolean started = false;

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
            return "text/plain";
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
     * Helper to create a fresh encoder instance for each test.
     */
    private PatternLayoutEncoderBase<String> newEncoder() {
        return new PatternLayoutEncoderBase<>();
    }

    // -------------------------------------------------------------------------
    // 1. pattern getter / setter
    // -------------------------------------------------------------------------

    @Test
    public void patternShouldBeSetAndReturned() {
        PatternLayoutEncoderBase<String> encoder = newEncoder();

        // default is null
        assertNull("Pattern should be null before it is set", encoder.getPattern());

        String p1 = "%msg%n";
        encoder.setPattern(p1);
        assertEquals("Getter must return the value set by setter", p1, encoder.getPattern());

        // change to a different value
        String p2 = "%d{HH:mm:ss} %-5level %logger - %msg%n";
        encoder.setPattern(p2);
        assertEquals("Getter must reflect the most recent pattern", p2, encoder.getPattern());

        // set to empty string
        encoder.setPattern("");
        assertEquals("Empty string pattern must be returned unchanged", "", encoder.getPattern());

        // set to null again
        encoder.setPattern(null);
        assertNull("Pattern can be reset to null", encoder.getPattern());
    }

    // -------------------------------------------------------------------------
    // 2. outputPatternAsHeader flag (default, setter, getter)
    // -------------------------------------------------------------------------

    @Test
    public void outputPatternAsHeaderDefaultsToFalse() {
        PatternLayoutEncoderBase<String> encoder = newEncoder();
        assertFalse("Default value of outputPatternAsHeader must be false", encoder.isOutputPatternAsHeader());
        assertFalse("Presentation header flag mirrors the same field", encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void setOutputPatternAsHeaderShouldToggleFlag() {
        PatternLayoutEncoderBase<String> encoder = newEncoder();

        encoder.setOutputPatternAsHeader(true);
        assertTrue("Flag must be true after setting to true", encoder.isOutputPatternAsHeader());
        assertTrue("Presentation flag must follow the same value", encoder.isOutputPatternAsPresentationHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse("Flag must be false after setting to false", encoder.isOutputPatternAsHeader());
        assertFalse("Presentation flag must follow the same value", encoder.isOutputPatternAsPresentationHeader());
    }

    // -------------------------------------------------------------------------
    // 3. deprecated setOutputPatternAsPresentationHeader
    // -------------------------------------------------------------------------

    @Test
    public void deprecatedPresentationHeaderSetterUpdatesUnderlyingField() {
        PatternLayoutEncoderBase<String> encoder = newEncoder();

        // set true via deprecated method
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Deprecated setter must set outputPatternAsHeader to true", encoder.isOutputPatternAsHeader());
        assertTrue("Presentation getter must now return true", encoder.isOutputPatternAsPresentationHeader());

        // set false via deprecated method
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("Deprecated setter must set outputPatternAsHeader to false", encoder.isOutputPatternAsHeader());
        assertFalse("Presentation getter must now return false", encoder.isOutputPatternAsPresentationHeader());
    }

    // -------------------------------------------------------------------------
    // 4. setLayout must always throw UnsupportedOperationException
    // -------------------------------------------------------------------------

    @Test(expected = UnsupportedOperationException.class)
    public void setLayoutAlwaysThrowsUnsupportedOperationException() {
        PatternLayoutEncoderBase<String> encoder = newEncoder();
        DummyLayout layout = new DummyLayout();

        // The call must throw; JUnit expects the exception via the @Test annotation.
        encoder.setLayout(layout);
    }

    @Test
    public void setLayoutExceptionMessageIsCorrect() {
        PatternLayoutEncoderBase<String> encoder = newEncoder();
        DummyLayout layout = new DummyLayout();

        try {
            encoder.setLayout(layout);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException uoe) {
            String expectedMessage = "one cannot set the layout of " + encoder.getClass().getName();
            assertEquals("Exception message must match the specification", expectedMessage, uoe.getMessage());
        }
    }
}
