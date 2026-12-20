package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_getPresentationHeaderPrefix_10_SBTest {

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} that exposes the
     * protected {@code getPresentationHeaderPrefix()} method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return null;
        }

        /**
         * {@link PatternLayoutBase} requires subclasses to provide a default
         * converter map. For the purpose of this test an empty map is sufficient.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        /**
         * Public wrapper that simply delegates to the protected method under test.
         */
        public String publicGetPresentationHeaderPrefix() {
            return super.getPresentationHeaderPrefix();
        }
    }

    @Test
    public void testGetPresentationHeaderPrefix() {
        TestPatternLayout layout = new TestPatternLayout();
        String prefix = layout.publicGetPresentationHeaderPrefix();

        // The default implementation should return CoreConstants.EMPTY_STRING,
        // which is defined as the empty string ("").
        assertEquals("The presentation header prefix should be the empty string",
                CoreConstants.EMPTY_STRING, prefix);
        assertTrue("The returned prefix should have length 0", prefix.isEmpty());
    }
}
