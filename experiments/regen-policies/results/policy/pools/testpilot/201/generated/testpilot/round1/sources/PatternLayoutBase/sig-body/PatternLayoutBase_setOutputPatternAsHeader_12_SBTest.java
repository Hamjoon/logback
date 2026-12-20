package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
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
 * Tests for {@link PatternLayoutBase#setOutputPatternAsHeader(boolean)}.
 *
 * The test verifies that the internal {@code outputPatternAsHeader} flag
 * influences the value returned by {@link PatternLayoutBase#getHeader()}.
 */
public class PatternLayoutBase_setOutputPatternAsHeader_12_SBTest {

    @Test
    public void testSetOutputPatternAsHeader() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            protected String writeLoopOnConverters(Object event) {
                // No actual conversion needed for this test.
                return "";
            }
        };

        // Define a pattern that we can later check in the header.
        final String testPattern = "%msg";

        // 1. By default the header should be null because the flag defaults to false.
        layout.setPattern(testPattern);
        assertNull("Header should be null when outputPatternAsHeader is false by default",
                layout.getHeader());

        // 2. Enable the flag and verify that the header now equals the pattern.
        layout.setOutputPatternAsHeader(true);
        assertEquals("Header should equal the pattern when outputPatternAsHeader is true",
                testPattern, layout.getHeader());

        // 3. Disable the flag again and verify that the header becomes null.
        layout.setOutputPatternAsHeader(false);
        assertNull("Header should be null again after disabling outputPatternAsHeader",
                layout.getHeader());
    }
}
