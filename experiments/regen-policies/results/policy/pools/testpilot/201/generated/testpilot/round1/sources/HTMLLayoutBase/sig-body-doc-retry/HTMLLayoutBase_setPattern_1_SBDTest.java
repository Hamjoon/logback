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

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tests for {@link HTMLLayoutBase#setPattern(String)}.
 */
public class HTMLLayoutBase_setPattern_1_SBDTest {

    @Test
    public void testSetPattern() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Minimal implementation – not used in this test.
                return "";
            }

            /**
             * Provide a dummy implementation for the abstract method required by
             * {@link HTMLLayoutBase}. The real implementation returns a map of
             * default converters; for this test an empty map is sufficient.
             */
            @Override
            protected Map<String, Supplier<Converter>> getDefaultConverterSupplierMap() {
                return new HashMap<>();
            }
        };

        // Verify the default value of the private 'pattern' field is null.
        Field patternField = HTMLLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertNull("Pattern should be null before setPattern is called", patternField.get(layout));

        // Set a non‑null pattern and verify the field is updated.
        String firstPattern = "%msg%n";
        layout.setPattern(firstPattern);
        assertEquals("Pattern field should contain the value set by setPattern",
                firstPattern, patternField.get(layout));

        // Change the pattern again to ensure the setter overwrites the previous value.
        String secondPattern = "%date %level %logger - %msg%n";
        layout.setPattern(secondPattern);
        assertEquals("Pattern field should reflect the most recent value set",
                secondPattern, patternField.get(layout));

        // Finally, set the pattern to null and verify the field becomes null.
        layout.setPattern(null);
        assertNull("Pattern field should be null after setting null", patternField.get(layout));
    }
}
