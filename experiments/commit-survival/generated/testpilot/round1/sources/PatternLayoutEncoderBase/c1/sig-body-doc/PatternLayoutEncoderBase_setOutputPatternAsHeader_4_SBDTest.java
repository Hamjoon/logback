package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SBDTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutEncoderBase}
     * required for exercising {@code setOutputPatternAsHeader(boolean)}.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {

        @Override
        protected PatternLayout<Object> createLayout() {
            // a very simple pattern layout – the actual pattern is irrelevant for this test
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern("%msg");
            return layout;
        }

        // The abstract methods from LayoutWrappingEncoder are already implemented
        // by the superclass; no further overrides are needed for this test.
    }

    @Test
    public void testSetOutputPatternAsHeader() {
        TestEncoder encoder = new TestEncoder();

        // By default the flag should be false
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());

        // Enable the header output
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting to true", encoder.isOutputPatternAsHeader());

        // Disable the header output again
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting to false", encoder.isOutputPatternAsHeader());
    }
}
