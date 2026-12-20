package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReplacingCompositeConverter#start()}.
 */
public class ReplacingCompositeConverter_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Create a concrete instance of the converter (generic type can be Object)
        ReplacingCompositeConverter<Object> converter = new ReplacingCompositeConverter<>();

        // Supply the two options: a regular expression and its replacement string
        List<String> options = Arrays.asList("a+", "X");
        // The parent class (Converter) exposes a public setter for the option list
        converter.setOptionList(options);

        // Invoke the method under test
        converter.start();

        // The converter should now be marked as started
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Verify that the internal compiled pattern matches the supplied regex
        Field patternField = ReplacingCompositeConverter.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Pattern compiledPattern = (Pattern) patternField.get(converter);
        assertNotNull("Compiled pattern should not be null after start()", compiledPattern);
        assertEquals("Compiled pattern should reflect the supplied regex", "a+", compiledPattern.pattern());

        // Verify that the replacement string has been stored correctly
        Field replacementField = ReplacingCompositeConverter.class.getDeclaredField("replacement");
        replacementField.setAccessible(true);
        String replacement = (String) replacementField.get(converter);
        assertEquals("Replacement string should be stored correctly", "X", replacement);
    }
}
