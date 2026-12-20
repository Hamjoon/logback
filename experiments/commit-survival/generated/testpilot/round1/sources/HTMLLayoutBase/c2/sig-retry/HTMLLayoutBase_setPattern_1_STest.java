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

import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#setPattern(String)}.
 */
public class HTMLLayoutBase_setPattern_1_STest {

    @Test
    public void testSetPattern() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getContentType() {
                return "text/html";
            }

            @Override
            public String doLayout(Object event) {
                // No actual formatting needed for this test
                return "";
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the test does not need any converters.
                return new HashMap<>();
            }
        };

        // Initially the pattern should be null
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Set a first pattern and verify it is stored correctly
        String firstPattern = "%date %level %msg%n";
        layout.setPattern(firstPattern);
        assertEquals("Pattern should match the value that was set", firstPattern, layout.getPattern());

        // Change the pattern and verify the new value is stored
        String secondPattern = "%logger - %msg";
        layout.setPattern(secondPattern);
        assertEquals("Pattern should be updated to the new value", secondPattern, layout.getPattern());

        // Setting a null pattern should result in a null value (no exception is thrown)
        layout.setPattern(null);
        assertNull("Pattern should become null when set to null", layout.getPattern());
    }
}
