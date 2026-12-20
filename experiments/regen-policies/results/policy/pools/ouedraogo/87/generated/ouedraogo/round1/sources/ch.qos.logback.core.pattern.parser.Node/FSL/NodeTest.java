package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class NodeTest {

    @Test
    public void testGettersAndInitialState() {
        Node n = new Node(Node.LITERAL, "testValue");
        assertEquals(Node.LITERAL, n.getType());
        assertEquals("testValue", n.getValue());
        assertNull(n.getNext());
    }

    @Test
    public void testSetNextAndPrintNext() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.SIMPLE_KEYWORD, "second");
        first.setNext(second);

        assertSame(second, first.getNext());

        // printNext should prepend " -> " to the second node's toString()
        String expectedPrefix = " -> ";
        String printNextResult = first.printNext();
        assertTrue(printNextResult.startsWith(expectedPrefix));
        assertTrue(printNextResult.endsWith(second.toString()));
    }

    @Test
    public void testEqualsReflexiveAndNull() {
        Node n = new Node(Node.COMPOSITE_KEYWORD, "x");
        assertTrue(n.equals(n));               // reflexive
        assertFalse(n.equals(null));           // compare with null
    }

    @Test
    public void testEqualsSymmetricAndTransitiveWithoutNext() {
        Node a = new Node(Node.LITERAL, "same");
        Node b = new Node(Node.LITERAL, "same");
        Node c = new Node(Node.LITERAL, "same");

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // ensure hashCode consistency for equal objects
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());
    }

    @Test
    public void testEqualsWithDifferentTypeOrValue() {
        Node typeDiff = new Node(Node.SIMPLE_KEYWORD, "same");
        Node valueDiff = new Node(Node.LITERAL, "different");

        Node base = new Node(Node.LITERAL, "same");

        assertFalse(base.equals(typeDiff));   // different type
        assertFalse(base.equals(valueDiff));  // same type, different value
    }

    @Test
    public void testEqualsWithNextChain() {
        Node leaf1 = new Node(Node.LITERAL, "leaf");
        Node leaf2 = new Node(Node.LITERAL, "leaf");

        Node head1 = new Node(Node.SIMPLE_KEYWORD, "head");
        Node head2 = new Node(Node.SIMPLE_KEYWORD, "head");

        head1.setNext(leaf1);
        head2.setNext(leaf2);

        assertTrue(head1.equals(head2));
        assertEquals(head1.hashCode(), head2.hashCode());

        // modify one chain – now they should differ
        leaf2.setNext(new Node(Node.LITERAL, "extra"));
        assertFalse(head1.equals(head2));
    }

    @Test
    public void testEqualsWhenValuesAreNull() {
        Node n1 = new Node(Node.LITERAL, null);
        Node n2 = new Node(Node.LITERAL, null);
        Node n3 = new Node(Node.LITERAL, "notNull");

        assertTrue(n1.equals(n2));
        assertFalse(n1.equals(n3));
    }

    @Test
    public void testHashCodeConsistency() {
        Node n1 = new Node(Node.COMPOSITE_KEYWORD, 123);
        Node n2 = new Node(Node.COMPOSITE_KEYWORD, 123);

        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // hashCode should stay the same across multiple invocations
        int first = n1.hashCode();
        int second = n1.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testToStringForLiteralWithoutNext() {
        Node n = new Node(Node.LITERAL, "abc");
        String s = n.toString();
        assertEquals("LITERAL(abc)", s);
    }

    @Test
    public void testToStringForLiteralWithNext() {
        Node leaf = new Node(Node.LITERAL, "leaf");
        Node head = new Node(Node.LITERAL, "head");
        head.setNext(leaf);

        String s = head.toString();
        // Expected format: LITERAL(head) -> leafNodeString
        assertTrue(s.startsWith("LITERAL(head) -> "));
        // The part after the arrow should be leaf's toString()
        String afterArrow = s.substring(s.indexOf("->") + 3);
        assertEquals(leaf.toString(), afterArrow);
    }

    @Test
    public void testToStringForNonLiteral() {
        Node n = new Node(Node.SIMPLE_KEYWORD, "kw");
        String s = n.toString();

        // For non‑LITERAL types the implementation falls back to Object.toString()
        // which contains the class name and the identity hash code.
        assertTrue(s.startsWith(n.getClass().getName() + "@"));
        // No arrow because next is null
        assertFalse(s.contains("->"));
    }

    @Test
    public void testPrintNextWhenNextIsNull() {
        Node n = new Node(Node.LITERAL, "solo");
        assertEquals("", n.printNext());
    }
}
