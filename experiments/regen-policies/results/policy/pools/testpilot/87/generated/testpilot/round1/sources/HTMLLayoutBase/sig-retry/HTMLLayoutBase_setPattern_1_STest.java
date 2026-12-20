package ch.qos.logback.core.html;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.classic.PatternLayout;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

public class HTMLLayoutBase_setPattern_1_STest {

    @Test
    public void testSetPattern() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getFooter() {
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Use Logback's default converter map so the pattern can be parsed
                return PatternLayout.DEFAULT_CONVERTER_MAP;
            }
        };

        // Provide a minimal context – required for the parser inside setPattern
        layout.setContext(new ContextBase());

        // The pattern we want to set
        String pattern = "%msg%n";

        // Invoke the method under test
        layout.setPattern(pattern);

        // ---- Verify that the internal pattern field was updated ----
        Field patternField = HTMLLayoutBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String actualPattern = (String) patternField.get(layout);
        assertEquals("The pattern field should be set to the supplied value", pattern, actualPattern);

        // ---- Verify that the pattern was parsed into a list of converters ----
        Field converterListField = HTMLLayoutBase.class.getDeclaredField("instanceConverterList");
        converterListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Converter<?>> converters = (List<Converter<?>>) converterListField.get(layout);

        assertNotNull("The instanceConverterList should be initialised after setPattern", converters);
        assertFalse("The instanceConverterList should contain at least one converter", converters.isEmpty());

        // The first converter for the pattern "%msg%n" should be a MessageConverter (or a subclass thereof)
        // We only assert that its class name contains "Message" to keep the test robust across
        // different Logback versions.
        String firstConverterClassName = converters.get(0).getClass().getSimpleName();
        assertThat("First converter should be a message converter",
                firstConverterClassName, containsString("Message"));
    }
}
