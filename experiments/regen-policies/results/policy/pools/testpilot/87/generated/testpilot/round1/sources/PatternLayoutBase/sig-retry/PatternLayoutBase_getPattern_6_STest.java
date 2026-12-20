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
import java.util.Map;

// Import the concrete PatternLayout implementation
import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Tests for {@link PatternLayoutBase#getPattern()}.
 */
public class PatternLayoutBase_getPattern_6_STest {

    @Test
    public void testGetPattern() {
        // Use a concrete subclass of PatternLayoutBase – PatternLayout – to exercise the method.
        PatternLayout<Object> layout = new PatternLayout<>();

        // Initially the pattern should be null because nothing has been set.
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Define a pattern and set it on the layout.
        String expectedPattern = "%msg%n";
        layout.setPattern(expectedPattern);

        // After setting, getPattern must return exactly the value we supplied.
        assertEquals("Pattern returned by getPattern() does not match the value set via setPattern()",
                     expectedPattern, layout.getPattern());

        // Changing the pattern again should be reflected immediately.
        String anotherPattern = "%date %-5level %logger - %msg%n";
        layout.setPattern(anotherPattern);
        assertEquals("Pattern should reflect the most recent value set", anotherPattern, layout.getPattern());
    }
}
