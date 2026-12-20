package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_parse_2_STest {

    @Test
    public void testParse() throws ScanException {
        // Pattern containing a literal followed by a converter
        Parser parser = new Parser("Hello %msg");
        Parser.Node root = parser.parse();

        // First node must be a literal node with the text "Hello "
        assertNotNull("Root node should not be null", root);
        assertEquals("Root node should be a literal", Parser.LITERAL, root.getType());
        assertEquals("Literal value is incorrect", "Hello ", root.getValue());

        // The next node must be a converter node for the %msg conversion word
        Parser.Node converterNode = root.getNext();
        assertNotNull("Converter node should not be null", converterNode);
        assertEquals("Node should be a converter", Parser.CONVERTER, converterNode.getType());
        assertEquals("Converter value is incorrect", "msg", converterNode.getValue());

        // No further nodes should be present
        assertNull("There should be no node after the converter", converterNode.getNext());
    }
}
