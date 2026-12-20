package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_E_3_SBTest {

    @Test
    public void testE() throws ScanException {
        // ------------------------------------------------------------
        // 1) When T() returns null, E() must return null and must not
        //    invoke Eopt().
        // ------------------------------------------------------------
        Parser parserWhenTNull = new Parser("") {
            @Override
            protected Node T() {
                // Simulate T() returning null
                return null;
            }

            @Override
            protected Node Eopt() {
                // If this method is called the test should fail
                fail("Eopt() must not be called when T() returns null");
                return null; // unreachable
            }
        };

        assertNull("E() should return null when T() returns null", parserWhenTNull.E());

        // ------------------------------------------------------------
        // 2) When T() returns a node and Eopt() returns another node,
        //    E() must return the first node and link its 'next' to the
        //    node returned by Eopt().
        // ------------------------------------------------------------
        final Parser.Node firstNode = new Parser.Node() {
            // No additional behaviour needed for the test
        };
        final Parser.Node secondNode = new Parser.Node() {
            // No additional behaviour needed for the test
        };

        Parser parserWithNodes = new Parser("") {
            @Override
            protected Node T() {
                return firstNode;
            }

            @Override
            protected Node Eopt() {
                return secondNode;
            }
        };

        Parser.Node resultNode = parserWithNodes.E();

        // The returned node must be the one produced by T()
        assertSame("E() should return the node produced by T()", firstNode, resultNode);
        // The 'next' link of the first node must point to the node produced by Eopt()
        assertSame("The 'next' of the first node must be set to the node returned by Eopt()",
                secondNode, resultNode.getNext());
    }
}
