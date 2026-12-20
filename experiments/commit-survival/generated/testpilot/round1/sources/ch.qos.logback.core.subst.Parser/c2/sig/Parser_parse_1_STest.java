package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.subst.LiteralNode;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_parse_1_STest {

    @Test
    public void testParse() throws ScanException {
        // Arrange: a simple pattern without any substitution tokens
        String pattern = "Hello, Logback!";
        Parser parser = new Parser(pattern);

        // Act: parse the pattern
        Node node = parser.parse();

        // Assert: the result must be a LiteralNode containing the original pattern
        assertTrue("Parsed node should be a LiteralNode", node instanceof LiteralNode);
        LiteralNode literalNode = (LiteralNode) node;
        assertEquals("LiteralNode should contain the original pattern", pattern, literalNode.getLiteral());
    }
}
