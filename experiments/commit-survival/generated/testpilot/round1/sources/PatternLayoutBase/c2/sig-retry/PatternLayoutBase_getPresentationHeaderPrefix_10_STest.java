package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;

/**
 * Test for the protected {@code getPresentationHeaderPrefix()} method of
 * {@link PatternLayoutBase}. The method is accessed via a concrete subclass that
 * exposes it as a public method.
 */
public class PatternLayoutBase_getPresentationHeaderPrefix_10_STest {

    /**
     * Concrete subclass that simply implements the abstract {@code doLayout}
     * and {@code getDefaultConverterMap} methods and provides a public accessor
     * for the protected method under test.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return null;
        }

        /** Required abstract method – we return an empty map for the test. */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        /** Exposes the protected method for testing. */
        public String publicGetPresentationHeaderPrefix() {
            return getPresentationHeaderPrefix();
        }
    }

    @Test
    public void testGetPresentationHeaderPrefix() {
        // Arrange
        TestPatternLayout layout = new TestPatternLayout();

        // Act
        String prefix = layout.publicGetPresentationHeaderPrefix();

        // Assert
        // The prefix must start with the platform line separator.
        assertThat(prefix, Matchers.startsWith(CoreConstants.LINE_SEPARATOR));
        // It must contain the expected marker (four hyphens) used by Logback.
        assertThat(prefix, Matchers.containsString("----"));
        // The prefix should be exactly the line separator followed by the marker,
        // possibly with a trailing space – we allow both forms.
        String expectedWithoutSpace = CoreConstants.LINE_SEPARATOR + "----";
        String expectedWithSpace = CoreConstants.LINE_SEPARATOR + "---- ";
        assertTrue("Unexpected presentation header prefix: " + prefix,
                prefix.equals(expectedWithoutSpace) || prefix.equals(expectedWithSpace));
    }
}
