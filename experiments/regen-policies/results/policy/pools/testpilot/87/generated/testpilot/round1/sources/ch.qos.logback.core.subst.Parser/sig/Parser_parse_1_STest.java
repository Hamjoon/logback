package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_parse_1_STest {

    @Test
    public void testParse() throws ScanException {
        // 1. Simple literal – should produce a LiteralNode with the same text.
        Parser literalParser = new Parser("SimpleLiteral");
        Node literalNode = literalParser.parse();
        assertTrue("Expected a LiteralNode for a plain string", literalNode instanceof LiteralNode);
        assertEquals("SimpleLiteral", ((LiteralNode) literalNode).getLiteral());

        // 2. Simple property – should produce a PropertyNode with the correct key.
        Parser propertyParser = new Parser("${my.prop}");
        Node propertyNode = propertyParser.parse();
        assertTrue("Expected a PropertyNode for a ${...} expression", propertyNode instanceof PropertyNode);
        assertEquals("my.prop", ((PropertyNode) propertyNode).getKey());

        // 3. Composite expression – literal + property + literal.
        Parser compositeParser = new Parser("prefix-${my.prop}-suffix");
        Node compositeNode = compositeParser.parse();
        assertTrue("Expected a CompositeNode for a mixed expression", compositeNode instanceof CompositeNode);
        CompositeNode composite = (CompositeNode) compositeNode;

        // The composite should contain exactly three children: literal, property, literal.
        assertEquals("CompositeNode should have three children", 3, composite.getChildren().size());

        // First child – literal "prefix-"
        Node first = composite.getChildren().get(0);
        assertTrue(first instanceof LiteralNode);
        assertEquals("prefix-", ((LiteralNode) first).getLiteral());

        // Second child – property "my.prop"
        Node second = composite.getChildren().get(1);
        assertTrue(second instanceof PropertyNode);
        assertEquals("my.prop", ((PropertyNode) second).getKey());

        // Third child – literal "-suffix"
        Node third = composite.getChildren().get(2);
        assertTrue(third instanceof LiteralNode);
        assertEquals("-suffix", ((LiteralNode) third).getLiteral());
    }
}
