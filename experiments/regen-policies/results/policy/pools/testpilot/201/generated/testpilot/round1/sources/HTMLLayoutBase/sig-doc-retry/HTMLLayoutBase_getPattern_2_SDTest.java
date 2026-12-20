package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link HTMLLayoutBase#getPattern()}.
 */
public class HTMLLayoutBase_getPattern_2_SDTest {

    @Test
    public void testGetPattern() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
                // For the purpose of this test we do not need any converters.
                return Collections.emptyMap();
            }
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
