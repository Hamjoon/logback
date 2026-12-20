package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

public class ReplacingCompositeConverter_transform_2_SBTest {

    @Test
    public void testTransform() {
        // Create a concrete instance of the protected class (anonymous subclass)
        ReplacingCompositeConverter<Object> converter = new ReplacingCompositeConverter<Object>() {};

        // --------------------------------------------------------------------
        // 1. When the converter is NOT started it must return the original input
        // --------------------------------------------------------------------
        converter.started = false;                     // protected field, accessible in same package
        String original = "abc foo xyz";
        String notStartedResult = converter.transform(null, original);
        assertEquals("When not started, transform should return the input unchanged",
                     original, notStartedResult);

        // --------------------------------------------------------------------
        // 2. When the converter IS started it must apply the regex replacement
        // --------------------------------------------------------------------
        converter.started = true;
        converter.pattern = Pattern.compile("foo");    // simple pattern that matches "foo"
        converter.replacement = "bar";

        String startedResult = converter.transform(null, original);
        assertEquals("When started, transform should replace occurrences of the pattern",
                     "abc bar xyz", startedResult);
    }
}
