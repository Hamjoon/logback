package ch.qos.logback.core.pattern.parser;

// Required imports
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Compiler;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.PatternParser;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Compiler_compile_1_STest {

    @Test
    public void testCompile() {
        // 1. Set up a simple pattern that contains only a literal string.
        String pattern = "Hello";

        // 2. Create a Logback context (required by the parser).
        ContextBase context = new ContextBase();

        // 3. Parse the pattern into a list of nodes.
        PatternParser parser = new PatternParser(context, pattern);
        List<Node> nodeList = parser.parse();

        // 4. Compile the node list into a converter chain.
        Compiler<Object> compiler = new Compiler<>(nodeList);
        Converter<Object> head = compiler.compile();

        // 5. Verify that the head of the chain is a LiteralConverter.
        assertTrue("The compiled converter should be a LiteralConverter",
                head instanceof LiteralConverter);

        // 6. Verify that the literal value produced by the converter matches the pattern.
        Object result = head.convert(null);
        assertEquals("The LiteralConverter should return the original literal string",
                pattern, result);
    }
}
