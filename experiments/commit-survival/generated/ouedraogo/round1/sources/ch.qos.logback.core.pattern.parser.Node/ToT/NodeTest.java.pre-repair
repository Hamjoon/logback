package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    /* -------------------------------------------------------------
     *  getType() / getValue() basic behavior
     * ------------------------------------------------------------- */
    @Test
    public void testGetTypeAndValue() {
        Node literalNode = new Node(Node.LITERAL, "text");
        assertEquals(Node.LITERAL, literalNode.getType());
        assertEquals("text", literalNode.getValue());

        Node simpleKeywordNode = new Node(Node.SIMPLE_KEYWORD);
        assertEquals(Node.SIMPLE_KEYWORD, simpleKeywordNode.getType());
        assertNull(simpleKeywordNode.getValue());

        Node compositeKeywordNode = new Node(Node.COMPOSITE_KEYWORD, 123);
        assertEquals(Node.COMPOSITE_KEYWORD, compositeKeywordNode.getType());
        assertEquals(123, compositeKeywordNode.getValue());
    }

    /* -------------------------------------------------------------
     *  setNext() / getNext() linkage
     * ------------------------------------------------------------- */
    @Test
    public void testNextLinkage() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        Node third = new Node(Node.LITERAL, "third");

        // initially no next
        assertNull(first.getNext());

        // link nodes
        first.setNext(second);
        assertSame(second, first.getNext());

        second.setNext(third);
        assertSame(third, second.getNext());

        // break a link
        second.setNext(null);
        assertNull(second.getNext());
    }

    /* -------------------------------------------------------------
     *  equals() contract – reflexive, symmetric, transitive, null, and
     *  different internal state
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsReflexiveSymmetricTransitive() {
        Node a = new Node(Node.LITERAL, "a");
        Node b = new Node(Node.LITERAL, "a");
        Node c = new Node(Node.LITERAL, "a");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsWithDifferentTypesOrValues() {
        Node typeDiff = new Node(Node.SIMPLE_KEYWORD, "a");
        Node valueDiff = new Node(Node.LITERAL, "different");

        Node base = new Node(Node.LITERAL, "a");

        assertFalse(base.equals(typeDiff));
        assertFalse(base.equals(valueDiff));
    }

    @Test
    public void testEqualsWithNullAndNonNode() {
        Node node = new Node(Node.LITERAL, "x");
        assertFalse(node.equals(null));
        assertFalse(node.equals("some string"));
    }

    @Test
    public void testEqualsWithLinkedNext() {
        Node head1 = new Node(Node.LITERAL, "head");
        Node tail1 = new Node(Node.LITERAL, "tail");
        head1.setNext(tail1);

        Node head2 = new Node(Node.LITERAL, "head");
        Node tail2 = new Node(Node.LITERAL, "tail");
        head2.setNext(tail2);

        Node headDifferentNext = new Node(Node.LITERAL, "head");
        Node otherTail = new Node(Node.LITERAL, "other");
        headDifferentNext.setNext(otherTail);

        // equal because entire chain matches
        assertTrue(head1.equals(head2));

        // not equal because next node differs
        assertFalse(head1.equals(headDifferentNext));
    }

    /* -------------------------------------------------------------
     *  hashCode() consistency with equals()
     * ------------------------------------------------------------- */
    @Test
    public void testHashCodeConsistency() {
        Node n1 = new Node(Node.LITERAL, "same");
        Node n2 = new Node(Node.LITERAL, "same");

        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // hashCode must stay the same across multiple invocations
        int firstHash = n1.hashCode();
        assertEquals(firstHash, n1.hashCode());
        assertEquals(firstHash, n1.hashCode());
    }

    /* -------------------------------------------------------------
     *  printNext() – when next is null and when it is present
     * ------------------------------------------------------------- */
    @Test
    public void testPrintNextWhenNull() {
        Node node = new Node(Node.LITERAL, "solo");
        assertEquals("", node.printNext());
    }

    @Test
    public void testPrintNextWhenPresent() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        first.setNext(second);

        String expected = " -> " + second.toString();
        assertEquals(expected, first.printNext());
    }

    /* -------------------------------------------------------------
     *  toString() – LITERAL case and default case
     * ------------------------------------------------------------- */
    @Test
    public void testToStringLiteralWithoutNext() {
        Node node = new Node(Node.LITERAL, "value");
        String str = node.toString();
        assertThat(str, startsWith("LITERAL(value)"));
        assertThat(str, not(containsString("->")));
    }

    @Test
    public void testToStringLiteralWithNext() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        first.setNext(second);

        String result = first.toString();

        // should contain the literal representation of the first node
        assertThat(result, startsWith("LITERAL(first)"));
        // and the arrow followed by the second node's toString()
        assertThat(result, containsString(" -> "));
        assertThat(result, endsWith(second.toString()));
    }

    @Test
    public void testToStringNonLiteralUsesObjectToString() {
        Node node = new Node(Node.SIMPLE_KEYWORD);
        String str = node.toString();

        // For non‑literal types the implementation falls back to super.toString()
        // which typically looks like "ch.qos.logback.core.pattern.parser.Node@<hash>"
        assertThat(str, startsWith(node.getClass().getName() + "@"));
        // No LITERAL prefix should appear
        assertThat(str, not(containsString("LITERAL(")));
    }

    /* -------------------------------------------------------------
     *  Edge case: value null for LITERAL type
     * ------------------------------------------------------------- */
    @Test
    public void testLiteralNodeWithNullValue() {
        Node node = new Node(Node.LITERAL, null);
        assertNull(node.getValue());

        // toString should render "LITERAL(null)"
        assertThat(node.toString(), startsWith("LITERAL(null)"));
    }

    /* -------------------------------------------------------------
     *  Complex chain equality (multiple next links)
     * ------------------------------------------------------------- */
    @Test
    public void testDeepChainEquality() {
        // Build chain A: n1 -> n2 -> n3
        Node n1 = new Node(Node.LITERAL, "1");
        Node n2 = new Node(Node.LITERAL, "2");
        Node n3 = new Node(Node.LITERAL, "3");
        n1.setNext(n2);
        n2.setNext(n3);

        // Build chain B with identical structure
        Node m1 = new Node(Node.LITERAL, "1");
        Node m2 = new Node(Node.LITERAL, "2");
        Node m3 = new Node(Node.LITERAL, "3");
        m1.setNext(m2);
        m2.setNext(m3);

        assertTrue(n1.equals(m1));
        assertEquals(n1.hashCode(), m1.hashCode());

        // Break equality by changing the tail value
        m3 = new Node(Node.LITERAL, "different");
        m2.setNext(m3);
        assertFalse(n1.equals(m1));
    }
}
