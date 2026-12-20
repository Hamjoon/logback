package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class PatternLayoutBase_isOutputPatternAsHeader_11_SBTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} so that we can
     * instantiate it and test the {@code isOutputPatternAsHeader()} getter.
     */
    private static class DummyPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No actual formatting needed for this test.
            return "";
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the concrete implementation does not need any converters for this test.
            return new HashMap<>();
        }
    }

    @Test
    public void testIsOutputPatternAsHeader() {
        DummyPatternLayout layout = new DummyPatternLayout();

        // By default the flag should be false.
        assertFalse("outputPatternAsHeader should be false by default",
                layout.isOutputPatternAsHeader());

        // Enable the flag via the public setter.
        layout.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting it",
                layout.isOutputPatternAsHeader());

        // Disable it again and verify.
        layout.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after resetting it",
                layout.isOutputPatternAsHeader());
    }
}
