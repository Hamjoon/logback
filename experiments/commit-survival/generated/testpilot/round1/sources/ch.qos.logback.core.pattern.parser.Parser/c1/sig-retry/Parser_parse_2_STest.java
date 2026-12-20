package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Converter;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Parser_parse_2_STest {

    @Test
    public void testParse() throws ScanException {
        // Simple pattern consisting only of literal text.
        Parser parser = new Parser("Hello");
        List<Converter<?>> converters = parser.parse();

        // The parser must always return a non‑null list.
        assertNotNull("Converter list should not be null", converters);
        // The list should contain at least one element for the literal.
        assertFalse("Converter list should not be empty", converters.isEmpty());

        // The first converter should be a LiteralConverter.
        Converter<?> first = converters.get(0);
        assertTrue("First converter should be a LiteralConverter",
                first instanceof LiteralConverter);

        // Verify that the literal stored in the converter matches the pattern string.
        LiteralConverter literalConverter = (LiteralConverter) first;
        assertEquals("Literal text should match pattern", "Hello", literalConverter.getLiteral());
    }
}
