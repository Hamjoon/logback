package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;

public class ReplacingCompositeConverter_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // ----------- case 1 : valid options (regex + replacement) -----------
        ReplacingCompositeConverter<Object> converter = new ReplacingCompositeConverter<Object>();
        List<String> opts = Arrays.asList("foo", "bar"); // regex = "foo", replacement = "bar"
        converter.setOptionList(opts);
        converter.start();

        // the converter should be marked as started
        assertTrue("Converter should be started with valid options", converter.isStarted());

        // internal 'pattern' field must be non‑null (i.e. compiled)
        Field patternField = ReplacingCompositeConverter.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        Object patternObj = patternField.get(converter);
        assertNotNull("Compiled pattern should be present", patternObj);

        // internal 'regex' field must contain the supplied regex
        Field regexField = ReplacingCompositeConverter.class.getDeclaredField("regex");
        regexField.setAccessible(true);
        assertEquals("Regex field should match the supplied value", "foo", regexField.get(converter));

        // ----------- case 2 : missing options (should not start) -----------
        ReplacingCompositeConverter<Object> converter2 = new ReplacingCompositeConverter<Object>();
        // No options are set here
        converter2.start();

        // the converter must not be marked as started
        assertFalse("Converter should not be started without options", converter2.isStarted());
    }
}
