package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including signatures) extracted from Node class
     * ----------------------------------------------------------------------
     *
     * public int getType()
     * public Object getValue()
     * public Node getNext()
     * public void setNext(Node next)
     * public boolean equals(Object o)
     * public int hashCode()
     * public String toString()
     *
     * ---------------------------------------------------------------------- */

    /**
     * Simple sanity test for getType() and getValue().
     */
    @Test
    public void testGetters_basic() {
        Node literalNode = new Node(Node.LITERAL, "hello");
        assertEquals(Node.LITERAL, literalNode.getType());
        assertEquals("hello", literalNode.getValue());

        Node simpleKeywordNode = new Node(Node.SIMPLE_KEYWORD);
        assertEquals(Node.SIMPLE_KEYWORD, simpleKeywordNode.getType());
        assertNull(simpleKeywordNode.getValue());
    }

    /**
     * Test getNext() and setNext() with a single link and with null.
     */
    @Test
    public void testNextLinking() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        // initially no next node
        assertNull(first.getNext());

        // link the nodes
        first.setNext(second);
        assertSame(second, first.getNext());

        // unlink (set to null)
        first.setNext(null);
        assertNull(first.getNext());
    }

    /**
     * Verify equals() works for:
     * - reflexivity
     * - symmetry
     * - transitivity
     * - handling of nulls and different classes
     * - deep equality of linked nodes
     */
    @Test
    public void testEquals_variousScenarios() {
        Node a1 = new Node(Node.LITERAL, "a");
        Node a2 = new Node(Node.LITERAL, "a");
        Node b = new Node(Node.LITERAL, "b");

        // reflexivity
        assertTrue(a1.equals(a1));

        // symmetry
        assertTrue(a1.equals(a2));
        assertTrue(a2.equals(a1));

        // inequality on value
        assertFalse(a1.equals(b));

        // inequality on type
        Node differentType = new Node(Node.SIMPLE_KEYWORD, "a");
        assertFalse(a1.equals(differentType));

        // null comparison
        assertFalse(a1.equals(null));

        // different class comparison
        assertFalse(a1.equals("some string"));

        // linked nodes equality (deep equality)
        Node a1Next = new Node(Node.SIMPLE_KEYWORD, "next");
        Node a2Next = new Node(Node.SIMPLE_KEYWORD, "next");
        a1.setNext(a1Next);
        a2.setNext(a2Next);
        assertTrue(a1.equals(a2));

        // change next node value -> not equal
        a2Next = new Node(Node.SIMPLE_KEYWORD, "different");
        a2.setNext(a2Next);
        assertFalse(a1.equals(a2));
    }

    /**
     * hashCode() must be consistent with equals().
     */
    @Test
    public void testHashCode_consistency() {
        Node n1 = new Node(Node.LITERAL, "xyz");
        Node n2 = new Node(Node.LITERAL, "xyz");
        Node n3 = new Node(Node.LITERAL, "different");

        // equal objects => same hash code
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());

        // unequal objects may have different hash codes (not a contract, but we test typical case)
        assertFalse(n1.equals(n3));
        // It's possible they collide, but with different strings the hash codes are very likely different
        assertThat(n1.hashCode(), not(equalTo(n3.hashCode())));
    }

    /**
     * toString() for LITERAL nodes, with and without a next node.
     */
    @Test
    public void testToString_literalNode() {
        Node leaf = new Node(Node.LITERAL, "leaf");
        String leafStr = leaf.toString();
        assertThat(leafStr, startsWith("LITERAL(leaf)"));
        assertFalse(leafStr.contains("->")); // no next node

        Node head = new Node(Node.LITERAL, "head");
        Node next = new Node(Node.LITERAL, "next");
        head.setNext(next);
        String chained = head.toString();
        // Expected format: LITERAL(head) -> LITERAL(next)
        assertThat(chained, startsWith("LITERAL(head)"));
        assertThat(chained, containsString(" -> "));
        assertThat(chained, endsWith(next.toString()));
    }

    /**
     * toString() for non‑LITERAL types – should fall back to Object.toString().
     */
    @Test
    public void testToString_nonLiteral() {
        Node simple = new Node(Node.SIMPLE_KEYWORD, "ignored");
        String s = simple.toString();
        // For non‑LITERAL, the first part is super.toString()
        assertThat(s, startsWith(simple.getClass().getName() + "@"));
        // No LITERAL pattern should appear
        assertThat(s, not(containsString("LITERAL")));

        // with a next node
        Node next = new Node(Node.LITERAL, "next");
        simple.setNext(next);
        String withNext = simple.toString();
        assertThat(withNext, containsString(" -> "));
        assertThat(withNext, endsWith(next.toString()));
    }

    /**
     * Edge case: value is null for a LITERAL node.
     */
    @Test
    public void testLiteralNodeWithNullValue() {
        Node nullValueNode = new Node(Node.LITERAL, null);
        String s = nullValueNode.toString();
        // Expected: LITERAL(null)
        assertThat(s, startsWith("LITERAL(null)"));
    }

    /**
     * Edge case: self‑referencing node (next points to itself).
     * toString() should not cause StackOverflow because printNext() only prints the reference,
     * not the whole chain recursively.
     */
    @Test
    public void testSelfReferencingNode() {
        Node self = new Node(Node.LITERAL, "self");
        self.setNext(self);
        String s = self.toString();
        // The string should contain " -> " and the default Object.toString of the node itself
        assertThat(s, containsString(" -> "));
        assertThat(s, containsString(self.getClass().getName() + "@"));
        // Equality with itself should still be true
        assertTrue(self.equals(self));
    }

    /**
     * Verify that setNext accepts null without throwing.
     */
    @Test
    public void testSetNextAcceptsNull() {
        Node n = new Node(Node.LITERAL, "test");
        // No exception expected
        n.setNext(null);
        assertNull(n.getNext());
    }
}
