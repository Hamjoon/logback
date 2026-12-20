package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setPattern_2_SBTest {

    // Minimal concrete subclass to expose the protected 'pattern' field for verification
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public void start() {
            // no-op for this test
        }

        @Override
        public Layout<Object> getLayout() {
            // not needed for the setPattern test
            return null;
        }

        // Expose the protected field for assertions
        public String getPatternValue() {
            return this.pattern;
        }
    }

    @Test
    public void testSetPattern() {
        TestEncoder encoder = new TestEncoder();

        // Initially the pattern should be null
        assertNull("Pattern should be null before setting", encoder.getPatternValue());

        // Set a non‑null pattern and verify it is stored correctly
        String expectedPattern = "myPattern %msg%n";
        encoder.setPattern(expectedPattern);
        assertEquals("Pattern should match the value set", expectedPattern, encoder.getPatternValue());

        // Set the pattern to null and verify the field is cleared
        encoder.setPattern(null);
        assertNull("Pattern should be null after setting to null", encoder.getPatternValue());
    }
}
