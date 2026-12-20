package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.subst.LiteralNode;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_parse_1_STest {

    @Test
    public void testParse() {
        // A simple pattern without any substitution should be parsed into a LiteralNode
        Parser parser = new Parser("plain");
        try {
            Node node = parser.parse();
            assertNotNull("Parser returned null", node);
            assertTrue("Expected a LiteralNode", node instanceof LiteralNode);
            LiteralNode literalNode = (LiteralNode) node;
            assertEquals("plain", literalNode.getValue());
        } catch (ScanException e) {
            fail("Parsing threw an unexpected ScanException: " + e.getMessage());
        }
    }
}
