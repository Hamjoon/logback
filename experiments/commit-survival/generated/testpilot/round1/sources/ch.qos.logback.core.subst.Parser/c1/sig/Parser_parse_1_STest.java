package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Parser_parse_1_STest {

    @Test
    public void testParse() throws ScanException {
        // Simple literal without any substitution tokens
        Parser parser = new Parser("hello");
        Parser.Node node = parser.parse();

        // The parser should return a LiteralNode for a plain string
        assertThat(node, Matchers.instanceOf(Parser.LiteralNode.class));

        // Verify that the literal stored in the node matches the input
        Parser.LiteralNode literalNode = (Parser.LiteralNode) node;
        assertEquals("hello", literalNode.getLiteral());
    }
}
