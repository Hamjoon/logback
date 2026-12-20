package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#getPattern()}.
 */
public class HTMLLayoutBase_getPattern_2_STest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }

            // HTMLLayoutBase (via PatternLayoutBase) requires this method to be implemented.
            @Override
            protected Map<String, Converter<?>> getDefaultConverterMap() {
                // Use the default converter map provided by Logback.
                return ConverterUtil.defaultConverterMap;
            }
        };

        // Initially the pattern should be null (no default is set in HTMLLayoutBase)
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Set a custom pattern and verify that getPattern returns the same value
        String expectedPattern = "%date %level %logger %msg%n";
        layout.setPattern(expectedPattern);
        assertEquals(
                "Pattern returned by getPattern() should match the value set via setPattern()",
                expectedPattern,
                layout.getPattern()
        );

        // Change the pattern again to ensure the getter reflects updates
        String newPattern = "%thread %msg";
        layout.setPattern(newPattern);
        assertEquals(
                "Pattern should be updated after calling setPattern() again",
                newPattern,
                layout.getPattern()
        );
    }
}
