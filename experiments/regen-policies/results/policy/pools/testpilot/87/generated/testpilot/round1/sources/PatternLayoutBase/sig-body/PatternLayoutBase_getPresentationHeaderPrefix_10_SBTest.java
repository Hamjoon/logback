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
 * Tests for {@link PatternLayoutBase#getPresentationHeaderPrefix()}.
 */
public class PatternLayoutBase_getPresentationHeaderPrefix_10_SBTest {

    @Test
    public void testGetPresentationHeaderPrefix() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }
        };

        // The default implementation should return CoreConstants.EMPTY_STRING.
        String prefix = layout.getPresentationHeaderPrefix();

        // Verify that the returned value is exactly the constant defined in CoreConstants.
        assertSame("The prefix should be the same instance as CoreConstants.EMPTY_STRING",
                CoreConstants.EMPTY_STRING, prefix);
        assertEquals("The prefix should be an empty string", "", prefix);
    }
}
