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

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#setPattern(String)}.
 */
public class HTMLLayoutBase_setPattern_1_SBTest {

    /**
     * Verifies that {@code setPattern} stores the supplied pattern string in the
     * internal {@code pattern} field. The test also checks that a {@code null}
     * argument is handled correctly (the field becomes {@code null}).
     *
     * @throws Exception if reflection fails
     */
    @Test
    public void testSetPattern() throws Exception {
        // Create a concrete instance of the otherwise abstract HTMLLayoutBase.
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String getContentType() {
                return "text/html";
            }

            // HTMLLayoutBase (via PatternLayoutBase) requires this method.
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // For the purpose of this test an empty map is sufficient.
                return Collections.emptyMap();
            }
        };

        // First, set a non‑null pattern and verify it is stored.
        String nonNullPattern = "%date %level %msg%n";
        layout.setPattern(nonNullPattern);

        Field patternField = HTMLLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String storedPattern = (String) patternField.get(layout);
        assertEquals("The pattern field should contain the value passed to setPattern",
                nonNullPattern, storedPattern);

        // Next, set a null pattern and verify the field becomes null.
        layout.setPattern(null);
        storedPattern = (String) patternField.get(layout);
        assertNull("The pattern field should be null after setPattern(null)", storedPattern);
    }
}
