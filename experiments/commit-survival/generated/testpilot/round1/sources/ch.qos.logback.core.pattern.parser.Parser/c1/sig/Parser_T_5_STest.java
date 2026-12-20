package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Parser;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_T_5_STest {

    @Test
    public void testT() throws ScanException {
        // Arrange: a simple literal pattern without any conversion specifiers
        Parser parser = new Parser("Hello");

        // Act: invoke the T() rule directly
        Parser.Node node = parser.T();

        // Assert: a node is returned
        assertNotNull("Parser.T() should return a non‑null node", node);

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
