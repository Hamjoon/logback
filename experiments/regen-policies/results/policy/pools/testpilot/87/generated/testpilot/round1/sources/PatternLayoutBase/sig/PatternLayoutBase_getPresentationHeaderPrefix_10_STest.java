package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        // Create a concrete subclass that exposes the protected method.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            // expose the protected method as public for testing
            public String getPresentationHeaderPrefixPublic() {
                return getPresentationHeaderPrefix();
            }
        };

        // Invoke the exposed method.
        String prefix = ((PatternLayoutBase<Object>) layout).getPresentationHeaderPrefixPublic();

        // The expected value is the platform line separator.
        String expected = CoreConstants.LINE_SEPARATOR;

        assertEquals("Presentation header prefix should be the platform line separator",
                     expected, prefix);
    }
}
