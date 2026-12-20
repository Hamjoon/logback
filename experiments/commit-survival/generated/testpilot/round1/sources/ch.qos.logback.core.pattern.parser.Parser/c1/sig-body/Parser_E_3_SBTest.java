package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_E_3_SBTest {

    @Test
    public void testE() throws ScanException {
        // Pattern containing two conversion specifiers – this forces E() to create
        // a linked list of two nodes (first node with a next node).
        Parser parser = new Parser("%msg %level");

        // Invoke the package‑private method E() directly (the test class is in the same package).
        Parser.Node firstNode = parser.E();

        // Basic sanity checks on the returned node chain.
        assertNotNull("E() should return a non‑null first node", firstNode);
        assertNotNull("First node should contain a converter", firstNode.getConverter());

        Parser.Node secondNode = firstNode.getNext();
        assertNotNull("When two conversion words are present, first node must have a next node", secondNode);
        assertNotNull("Second node should also contain a converter", secondNode.getConverter());

        // No further nodes should exist for this simple pattern.
        assertNull("There should be no third node for the given pattern", secondNode.getNext());
    }
}
