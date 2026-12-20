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
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#getPattern()}.
 */
public class HTMLLayoutBase_getPattern_2_SDTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override public String getHeader() { return ""; }
            @Override public String getFooter() { return ""; }
            @Override public String getPresentationHeader() { return ""; }
            @Override public String getPresentationFooter() { return ""; }
        };

        // By default HTMLLayoutBase should initialise the pattern to its default value.
        // The default pattern is defined in the source as "%date %level %logger %msg".
        String defaultPattern = "%date %level %logger %msg";
        assertEquals("Default pattern should match the constant defined by HTMLLayoutBase",
                     defaultPattern, layout.getPattern());

        // Change the pattern and verify that the getter reflects the new value.
        String newPattern = "%msg%n%caller{1}";
        layout.setPattern(newPattern);
        assertEquals("Pattern should be updated after calling setPattern()", newPattern, layout.getPattern());
    }
}
