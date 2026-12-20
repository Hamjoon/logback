package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_parse_2_SBTest {

    @Test
    public void testParse() throws ScanException {
        // Simple pattern containing a single conversion word
        Parser parser = new Parser("%msg");
        Parser.Node root = parser.parse();

        // The parser must always return a non‑null root node
        assertNotNull("Root node should not be null", root);

        // The first node produced for a pattern is a literal node (the text before the first conversion)
        // For the pattern "%msg" this literal is empty.
        assertEquals("Root node should be a literal node",
                Parser.Node.LITERAL_NODE, root.type);
        assertEquals("Root literal value should be empty", "", root.value);

        // The next node must be the converter node representing the %msg conversion
        Parser.Node converterNode = root.next;
        assertNotNull("Converter node should follow the literal node", converterNode);
        assertEquals("Node should be a converter node",
                Parser.Node.CONVERTER_NODE, converterNode.type);
        assertEquals("Converter node should represent the 'msg' conversion",
                "msg", converterNode.value);

        // No further nodes should be present for this simple pattern
        assertNull("There should be no node after the converter node", converterNode.next);
    }
}
