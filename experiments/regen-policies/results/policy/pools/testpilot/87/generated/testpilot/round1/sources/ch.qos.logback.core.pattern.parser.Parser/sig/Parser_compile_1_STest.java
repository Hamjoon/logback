package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Parser;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_compile_1_STest {

    @Test
    public void testCompile() {
        // Arrange: create a parser and parse a simple literal pattern.
        Parser parser = new Parser();
        // The pattern contains only literal text, so the resulting node tree
        // should consist of a single literal node.
        Parser.Node top = parser.parse("Hello");

        // Act: compile the node tree into a converter chain.
        Map<String, String> emptyMap = Collections.emptyMap();
        Converter<?> converter = parser.compile(top, emptyMap);

        // Assert: the compilation must succeed and produce a LiteralConverter.
        assertNotNull("The compiled converter must not be null", converter);
        assertEquals("The top converter should be a LiteralConverter",
                LiteralConverter.class.getName(),
                converter.getClass().getName());

        // The literal converter should have no next element in the chain
        // because the pattern contains only a single literal node.
        assertNull("There should be no next converter in the chain", converter.getNext());
    }
}
