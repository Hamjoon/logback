package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.endsWith;

public class Parser_compile_1_SBTest {

    @Test
    public void testCompile() {
        // Arrange: create a parser with a dummy context and a simple pattern
        Parser parser = new Parser("%msg");
        parser.setContext(new ContextBase());

        // Parse the pattern – the parse() method returns a list of nodes
        List<Parser.Node> nodeList = parser.parse();

        // No custom converters are supplied
        Map<String, String> converterMap = new HashMap<>();

        // Act: compile the node list into a converter chain
        Converter<?> converter = parser.compile(nodeList, converterMap);

        // Assert: a non‑null converter is returned and its concrete type ends with
        // "MessageConverter" (the exact class name may vary between Logback versions)
        assertNotNull("Compiled converter should not be null", converter);
        assertThat("Compiled converter should be a MessageConverter",
                converter.getClass().getSimpleName(), endsWith("MessageConverter"));
    }
}
