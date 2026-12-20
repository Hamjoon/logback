package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_parse_2_SBTest {

    @Test
    public void testParse() throws ScanException {
        // Simple pattern containing a single conversion word.
        // The core parser knows the %msg conversion (MessageConverter) via the default
        // conversion rule set that lives in the core package.
        Parser parser = new Parser("%msg");
        Parser.Node node = parser.parse();

        // The parse method must never return null for a syntactically correct pattern.
        assertNotNull("The root node should not be null", node);

        // The node should carry a concrete Converter type.
        assertNotNull("The node's type should be set", node.type);
        assertTrue("The node's type must be a subclass of Converter",
                Converter.class.isAssignableFrom(node.type));

        // For a pattern consisting of a single conversion word there must be no
        // subsequent sibling nodes.
        assertNull("There should be no next sibling node for a single conversion", node.next);

        // The node should not have any child nodes because %msg does not contain
        // nested conversion specifications.
        assertNull("The node should not have a child node for %msg", node.child);
    }
}
