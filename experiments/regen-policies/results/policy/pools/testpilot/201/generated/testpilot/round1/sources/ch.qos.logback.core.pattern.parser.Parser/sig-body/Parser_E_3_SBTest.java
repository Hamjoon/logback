package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_E_3_SBTest {

    @Test
    public void testE() throws ScanException {
        // -----------------------------------------------------------------
        // 1. Empty pattern – E() should return null (T() returns null)
        // -----------------------------------------------------------------
        Parser parser = new Parser(new ContextAwareBase());
        parser.setPattern("");
        Parser.Node emptyRoot = parser.parse();          // parse() internally invokes E()
        assertNull("When the pattern is empty the root node must be null", emptyRoot);

        // -----------------------------------------------------------------
        // 2. Non‑empty pattern – verify that E() builds a linked list of nodes:
        //    a literal node followed by a converter node (%msg)
        // -----------------------------------------------------------------
        parser.setPattern("Hello %msg");
        Parser.Node root = parser.parse();               // again, parse() uses E()
        assertNotNull("Root node must not be null for a non‑empty pattern", root);

        // The first node must be a literal node (the text "Hello ")
        String firstNodeClass = root.getClass().getSimpleName();
        assertEquals("First node should be a LiteralNode", "LiteralNode", firstNodeClass);

        // The second node must be a converter node (for %msg)
        Parser.Node second = root.getNext();
        assertNotNull("There must be a second node representing the %msg converter", second);
        String secondNodeClass = second.getClass().getSimpleName();
        // The concrete class name varies between Logback versions (e.g., ConverterNode, MessageConverterNode)
        // – we only require that it contains the word “Converter”.
        assertTrue("Second node should be a converter node", secondNodeClass.contains("Converter"));

        // No further nodes should exist
        assertNull("There should be no node after the %msg converter", second.getNext());
    }
}
