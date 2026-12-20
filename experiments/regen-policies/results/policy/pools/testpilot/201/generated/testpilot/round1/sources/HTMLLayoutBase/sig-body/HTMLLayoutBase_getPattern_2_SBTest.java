package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.classic.spi.ILoggingEvent;   // concrete event type for the generic parameter
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#getPattern()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The default pattern is {@code null} when the layout is freshly instantiated.</li>
 *   <li>After invoking {@code setPattern(String)} the same value is returned by {@code getPattern()}.</li>
 * </ul>
 */
public class HTMLLayoutBase_getPattern_2_SBTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<ILoggingEvent> layout = new HTMLLayoutBase<ILoggingEvent>() {
            @Override
            public String doLayout(ILoggingEvent event) {
                // Not needed for this test.
                return null;
            }
        };

        // 1. Verify the initial state – pattern should be null.
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // 2. Set a pattern and verify that getPattern returns the exact value.
        String expectedPattern = "%date %level %msg%n";
        layout.setPattern(expectedPattern);
        assertEquals("Pattern returned by getPattern() must match the value set via setPattern()",
                     expectedPattern, layout.getPattern());
    }
}
