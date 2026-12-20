package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.endsWith;

public class Parser_compile_1_SBTest {

    @Test
    public void testCompile() {
        // Arrange: create a parser with a dummy context
        Parser parser = new Parser();
        parser.setContext(new ContextBase());

        // Parse a simple pattern that is always present in Logback core
        // %msg expands to the message of the logging event
        Parser.Node top = parser.parse("%msg");

        // No custom converters are supplied
        Map<String, String> converterMap = new HashMap<>();

        // Act: compile the node tree into a converter chain
        Converter<?> converter = parser.compile(top, converterMap);

        // Assert: a non‑null converter is returned and its concrete type is the
        // MessageConverter used by Logback core (the exact class name may vary
        // between Logback versions, but it always ends with "MessageConverter").
        assertNotNull("Compiled converter should not be null", converter);
        assertThat("Compiled converter should be a MessageConverter",
                converter.getClass().getSimpleName(), endsWith("MessageConverter"));
    }
}
