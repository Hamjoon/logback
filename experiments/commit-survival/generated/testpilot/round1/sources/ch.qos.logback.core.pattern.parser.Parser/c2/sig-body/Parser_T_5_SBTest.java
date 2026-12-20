package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_T_5_SBTest {

    @Test
    public void testT() throws ScanException {
        // Pattern consisting of a single literal token.
        Parser parser = new Parser("simpleLiteral");

        // First call to T() should return a LITERAL node with the whole pattern as its value.
        Parser.Node node = parser.T();

        // Verify that a node was produced.
        assertNotNull("Node should not be null", node);

        // The node type should be LITERAL (package‑private constant, accessible because the test is in the same package).
        assertEquals("Node type should be LITERAL", Parser.Node.LITERAL, node.type);

        // The node value must match the original pattern string.
        assertEquals("Node value should match the literal text", "simpleLiteral", node.value);

        // Subsequent call to T() should return null because there are no more tokens.
        Parser.Node secondNode = parser.T();
        assertNull("No more tokens should result in a null node", secondNode);
    }
}
