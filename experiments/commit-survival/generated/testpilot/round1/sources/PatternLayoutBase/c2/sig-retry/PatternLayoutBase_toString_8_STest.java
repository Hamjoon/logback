package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link PatternLayoutBase#toString()}.
 */
public class PatternLayoutBase_toString_8_STest {

    /**
     * A concrete, minimal implementation of {@link PatternLayoutBase}
     * used only for exercising {@code toString()}.
     */
    private static class NamedPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public void start() {
            // No‑op – we only need a concrete class for the test.
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // For the purpose of this test an empty map is sufficient.
            return new HashMap<>();
        }
    }

    @Test
    public void testToString() {
        // Create an instance of the concrete subclass.
        NamedPatternLayout layout = new NamedPatternLayout();

        // 1. Verify the default representation when no pattern has been set.
        String defaultString = layout.toString();
        assertThat(defaultString,
                Matchers.equalTo("NamedPatternLayout(null)"));

        // 2. Set a pattern and verify that the representation reflects it.
        layout.setPattern("myPattern");
        String withPattern = layout.toString();
        assertThat(withPattern,
                Matchers.equalTo("NamedPatternLayout(myPattern)"));
    }
}
