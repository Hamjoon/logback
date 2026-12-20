package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

public class PatternLayoutBase_getPresentationHeader_13_SBTest {

    /**
     * Tests the {@code getPresentationHeader()} method of {@link PatternLayoutBase}.
     * <p>
     * The method should return {@code getPresentationHeaderPrefix() + pattern}
     * when {@code outputPatternAsHeader} is {@code true}, and delegate to the
     * superclass (which returns {@code null}) when the flag is {@code false}.
     */
    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of the abstract PatternLayoutBase
        TestPatternLayout layout = new TestPatternLayout();

        // Configure the layout
        layout.setPattern("%msg");
        layout.setOutputPatternAsHeader(true);

        // When the flag is true the header must be prefix + pattern
        String headerWhenTrue = layout.getPresentationHeader();
        String expectedHeader = layout.getPresentationHeaderPrefixPublic() + "%msg";
        assertEquals("Header should be prefix + pattern when outputPatternAsHeader is true",
                expectedHeader, headerWhenTrue);

        // Switch the flag to false – the method should now return the superclass value (null)
        layout.setOutputPatternAsHeader(false);
        String headerWhenFalse = layout.getPresentationHeader();
        assertNull("Header should be null when outputPatternAsHeader is false", headerWhenFalse);
    }

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} required for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }

        /**
         * Exposes the protected {@code getPresentationHeaderPrefix()} for verification.
         */
        public String getPresentationHeaderPrefixPublic() {
            return super.getPresentationHeaderPrefix();
        }

        /**
         * Provides a concrete implementation of the abstract method required by
         * {@link PatternLayoutBase}. For the purpose of this test an empty map is sufficient.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }
}
