package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Parser_T_5_STest {

    @Test
    public void testT() throws ScanException {
        // Arrange: a simple literal pattern without any conversion specifiers
        Parser parser = new Parser("Hello");

        // Act: parse the pattern (the top‑level rule is invoked internally)
        List<Parser.Node> nodes = parser.parse();

        // Assert: a node list is returned and contains at least one node
        assertNotNull("Parser.parse() should return a non‑null list", nodes);
        assertFalse("Parser.parse() should return at least one node", nodes.isEmpty());

        // Grab the first (and only) node
        Parser.Node node = nodes.get(0);
        assertNotNull("Node should not be null", node);

        // The node must contain a LiteralConverter
        assertNotNull("Node must contain a converter", node.getConverter());
        assertTrue("Converter should be a LiteralConverter",
                node.getConverter() instanceof LiteralConverter);

        // The converter should output the original literal string
        Object result = node.getConverter().convert(null);
        assertEquals("LiteralConverter should return the original text",
                "Hello", result);
    }
}
