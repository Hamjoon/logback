package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

public class Parser_compile_1_SDTest {

    @Test
    public void testCompile() {
        // Arrange: create a parser for a simple literal pattern
        Parser<Object> parser = new Parser<>("Hello");
        Parser.Node<Object> top = parser.parse();

        // Act: compile the node tree into a converter chain
        Converter<Object> head = parser.compile(top, Collections.emptyMap());

        // Assert: the head of the chain must be a LiteralConverter with the correct literal
        assertNotNull("Compiled converter chain should not be null", head);
        assertEquals("LiteralConverter", head.getClass().getSimpleName());

        // The concrete type is known, so we can safely cast to inspect the literal value
        LiteralConverter literalConverter = (LiteralConverter) head;
        assertEquals("Literal text should match the pattern", "Hello", literalConverter.getLiteral());

        // No further converters should be present for a pure‑literal pattern
        assertNull("There should be no next converter for a single literal", literalConverter.getNext());
    }
}
