package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link Parser#E()}.
 *
 * The method under test is:
 *
 * <pre>
 * Node E() throws ScanException {
 *     Node t = T();
 *     if (t == null) {
 *         return null;
 *     }
 *     Node eOpt = Eopt();
 *     if (eOpt != null) {
 *         t.setNext(eOpt);
 *     }
 *     return t;
 * }
 * </pre>
 *
 * The test covers the three logical branches:
 * <ul>
 *   <li>T() returns {@code null} → {@code E()} returns {@code null}.</li>
 *   <li>T() returns a node and Eopt() returns {@code null} → the node is returned unchanged.</li>
 *   <li>T() returns a node and Eopt() returns another node → the first node's {@code setNext}
 *       is invoked with the second node and the first node is returned.</li>
 * </ul>
 */
public class Parser_E_3_SBTest {

    /**
     * A tiny concrete subclass of {@link Parser} that lets us control the
     * behaviour of the protected {@code T()} and {@code Eopt()} methods.
     * Because the test class lives in the same package as {@link Parser},
     * it can access the package‑private {@link Parser.Node} type.
     */
    private static class TestParser extends Parser {

        private Node tNode;          // value to be returned by T()
        private Node eNode;          // value to be returned by Eopt()
        private boolean returnNullT; // if true, T() returns null
        private boolean returnNullEopt; // if true, Eopt() returns null

        TestParser(String pattern) {
            super(pattern);
        }

        void setTNode(Node node) {
            this.tNode = node;
        }

        void setENode(Node node) {
            this.eNode = node;
        }

        void setReturnNullT(boolean b) {
            this.returnNullT = b;
        }

        void setReturnNullEopt(boolean b) {
            this.returnNullEopt = b;
        }

        @Override
        protected Node T() {
            return returnNullT ? null : tNode;
        }

        @Override
        protected Node Eopt() {
            return returnNullEopt ? null : eNode;
        }
    }

    /**
     * 1) T() returns null → E() must return null and never call Eopt().
     */
    @Test
    public void testE_TReturnsNull() throws ScanException {
        TestParser parser = new TestParser("");
        parser.setReturnNullT(true);          // force T() → null
        parser.setReturnNullEopt(true);       // irrelevant, but makes intent clear

        Parser.Node result = parser.E();
        assertNull("When T() returns null, E() should return null", result);
    }

    /**
     * 2) T() returns a node, Eopt() returns null → node returned unchanged.
     */
    @Test
    public void testE_TReturnsNode_EoptReturnsNull() throws ScanException {
        TestParser parser = new TestParser("");

        // create a concrete Node instance (Parser.Node is a concrete static class)
        Parser.Node tNode = new Parser.Node();
        parser.setTNode(tNode);
        parser.setReturnNullEopt(true);   // force Eopt() → null

        Parser.Node result = parser.E();
        assertSame("When Eopt() returns null, E() should return the node from T()", tNode, result);

        // verify that the 'next' link was not set (remains null)
        assertNull("next should stay null when Eopt() is null", getNextField(tNode));
    }

    /**
     * 3) T() returns a node, Eopt() returns another node → setNext called.
     */
    @Test
    public void testE_TReturnsNode_EoptReturnsNode() throws ScanException {
        TestParser parser = new TestParser("");

        Parser.Node tNode = new Parser.Node();
        Parser.Node eNode = new Parser.Node();

        parser.setTNode(tNode);
        parser.setENode(eNode);
        parser.setReturnNullEopt(false);   // Eopt() returns eNode

        Parser.Node result = parser.E();
        assertSame("E() should return the node produced by T()", tNode, result);

        // verify that tNode.next points to eNode
        assertSame("setNext should have linked the two nodes", eNode, getNextField(tNode));
    }

    /**
     * Helper that uses reflection to read the package‑private {@code next}
     * field of {@link Parser.Node}.  This avoids depending on any public
     * accessor that may not exist.
     */
    private static Parser.Node getNextField(Parser.Node node) {
        try {
            java.lang.reflect.Field nextField = Parser.Node.class.getDeclaredField("next");
            nextField.setAccessible(true);
            return (Parser.Node) nextField.get(node);
        } catch (Exception e) {
            throw new AssertionError("Unable to access Parser.Node.next field", e);
        }
    }
}
