package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.LiteralConverter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_parse_2_STest {

    @Test
    public void testParse() throws ScanException {
        // Simple pattern consisting only of literal text.
        Parser parser = new Parser("Hello");
        Parser.Node root = parser.parse();

        // The parser must always return a non‑null root node.
        assertNotNull("Root node should not be null", root);

        // The first real node is the child of the root sentinel.
        Parser.Node child = root.getChild();
        assertNotNull("Child node should not be null", child);

        // For a literal pattern the associated converter must be a LiteralConverter.
        assertTrue("Converter should be a LiteralConverter",
                child.getConverter() instanceof LiteralConverter);

        // Verify that the literal stored in the converter matches the pattern string.
        LiteralConverter literalConverter = (LiteralConverter) child.getConverter();
        assertEquals("Literal text should match pattern", "Hello", literalConverter.getLiteral());
    }
}
