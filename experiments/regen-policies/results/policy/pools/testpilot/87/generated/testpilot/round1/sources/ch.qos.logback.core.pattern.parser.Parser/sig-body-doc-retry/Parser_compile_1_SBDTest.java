package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Parser_compile_1_SBDTest {

    /**
     * Verify that {@link Parser#compile(Node, Map)} correctly builds a converter chain
     * from a literal node followed by a custom converter node.
     */
    @Test
    public void testCompile() {
        // --------------------------------------------------------------------
        // 1. Prepare a Parser instance (no special context required for this test)
        // --------------------------------------------------------------------
        // The Parser class in the version used by the tests is not generic,
        // therefore we instantiate it as a raw type.
        Parser parser = new Parser();

        // --------------------------------------------------------------------
        // 2. Create a simple node list:  literal "Hello "  ->  converter "my"
        // --------------------------------------------------------------------
        // Node, LITERAL and CONVERTER are public static members of Parser,
        // so they can be accessed directly.
        Parser.Node literalNode   = new Parser.Node(Parser.LITERAL, "Hello ");
        Parser.Node converterNode = new Parser.Node(Parser.CONVERTER, "my");

        // link the nodes (the parser expects a doubly‑linked list)
        literalNode.next = converterNode;
        converterNode.previous = literalNode;

        // --------------------------------------------------------------------
        // 3. Register a custom converter class under the name "my"
        // --------------------------------------------------------------------
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("my", TestConverter.class.getName());

        // --------------------------------------------------------------------
        // 4. Compile the node list into a converter chain
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Object> head = (Converter<Object>) parser.compile(literalNode, converterMap);

        // --------------------------------------------------------------------
        // 5. Assertions
        // --------------------------------------------------------------------
        // The first element must be a literal converter (its class name ends with
        // "LiteralPatternConverter").
        assertNotNull("Head of the chain must not be null", head);
        assertTrue("First converter should be a literal pattern converter",
                head.getClass().getSimpleName().endsWith("LiteralPatternConverter"));

        // The next element must be an instance of our custom TestConverter.
        Converter<Object> second = head.getNext();
        assertNotNull("Second converter must not be null", second);
        assertTrue("Second converter should be an instance of TestConverter",
                second instanceof TestConverter);

        // There should be no further converters.
        assertNull("Chain should terminate after the custom converter", second.getNext());
    }

    /**
     * Simple custom converter used only for this test. It returns a constant
     * string so that we can easily recognise it if needed.
     */
    public static class TestConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return "test";
        }
    }
}
