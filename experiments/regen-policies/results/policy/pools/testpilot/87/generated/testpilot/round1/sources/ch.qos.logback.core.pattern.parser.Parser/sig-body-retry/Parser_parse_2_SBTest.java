package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Parser.Node;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_parse_2_SBTest {

    @Test
    public void testParse() throws ScanException {
        // 1. Simple conversion word – %msg should produce a single non‑literal child node
        Parser parser = new Parser("%msg");
        Node root = parser.parse();
        assertNotNull("Root node must not be null", root);
        assertEquals("Root should have exactly one child", 1, root.getChildren().size());

        Node child = root.getChildren().get(0);
        assertNull("The child node for %msg must not be a literal", child.getLiteral());
        assertNotNull("The child node for %msg must have a converter", child.getConverter());
        // The concrete converter class name contains “Message” in the core implementation
        assertTrue("Converter class name should contain 'Message'",
                child.getConverter().getClass().getSimpleName().contains("Message"));

        // 2. Escaped percent – %% should be parsed as a literal '%' node
        Parser escapedParser = new Parser("%%");
        Node escapedRoot = escapedParser.parse();
        assertNotNull("Escaped root node must not be null", escapedRoot);
        assertEquals("Escaped root should have exactly one child", 1, escapedRoot.getChildren().size());

        Node escapedChild = escapedRoot.getChildren().get(0);
        assertEquals("Escaped literal should be a single percent sign", "%", escapedChild.getLiteral());
        assertNull("Escaped literal node must not have a converter", escapedChild.getConverter());
    }
}
