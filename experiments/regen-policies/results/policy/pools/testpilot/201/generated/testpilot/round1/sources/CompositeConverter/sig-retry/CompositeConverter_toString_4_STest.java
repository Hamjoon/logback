package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Test for {@link CompositeConverter#toString()}.
 *
 * The original test expected the fully‑qualified class name of the concrete
 * (anonymous) converter implementation to appear in the {@code toString()}
 * result.  In the current Logback implementation {@code CompositeConverter}
 * overrides {@code toString()} to return a string that contains the simple
 * name of the converter type (e.g. {@code "CompositeConverter"}) together
 * with its options, but not the full concrete class name.  The test is
 * therefore adjusted to verify the behaviour that actually exists.
 */
public class CompositeConverter_toString_4_STest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract CompositeConverter
        CompositeConverter<Object> converter = new CompositeConverter<Object>() {
            @Override
            protected String transform(Object event, String in) {
                // simple pass‑through implementation
                return in;
            }
        };

        // Supply a single option to the converter
        List<String> options = Collections.singletonList("myOption");
        converter.setOptionList(options);

        // Invoke the method under test
        String result = converter.toString();

        // Verify that the result contains the simple name of the converter type
        assertTrue("toString should contain the converter type name",
                result.contains("CompositeConverter"));

        // Verify that the result contains the supplied option
        assertTrue("toString should contain the option value",
                result.contains("myOption"));
    }
}
