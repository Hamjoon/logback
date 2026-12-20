package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link PatternLayoutBase#getPresentationHeaderPrefix()}.
 */
public class PatternLayoutBase_getPresentationHeaderPrefix_10_STest {

    /**
     * Verifies that the protected {@code getPresentationHeaderPrefix()} method returns the
     * line‑separator constant defined in {@link CoreConstants}.
     */
    @Test
    public void testGetPresentationHeaderPrefix() {
        // Create a concrete subclass that implements the abstract method and
        // exposes the protected method as public for testing.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient.
                return new HashMap<>();
            }

            // expose the protected method as public for testing
            public String getPresentationHeaderPrefixPublic() {
                return getPresentationHeaderPrefix();
            }
        };

        // Invoke the exposed method.
        String prefix = layout.getPresentationHeaderPrefixPublic();

        // The expected value is the platform line separator.
        String expected = CoreConstants.LINE_SEPARATOR;

        assertEquals("Presentation header prefix should be the platform line separator",
                     expected, prefix);
    }
}
