package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    @Test
    public void testConstructorAndGetters_NoValue() {
        Node n = new Node(Node.SIMPLE_KEYWORD);
        assertEquals(Node.SIMPLE_KEYWORD, n.getType());
        assertNull(n.getValue());
        assertNull(n.getNext());
    }

    @Test
    public void testConstructorAndGetters_WithValue() {
        String val = "literalValue";
        Node n = new Node(Node.LITERAL, val);
        assertEquals(Node.LITERAL, n.getType());
        assertEquals(val, n.getValue());
        assertNull(n.getNext());
    }

    @Test
    public void testSetAndGetNext() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.COMPOSITE_KEYWORD, "second");
        first.setNext(second);
        assertSame(second, first.getNext());
    }

    @Test
    public void testEqualsReflexive() {
        Node n = new Node(Node.LITERAL, "x");
        assertTrue(n.equals(n));
    }

    @Test
    public void testEqualsSymmetricAndHashCode() {
        Node a = new Node(Node.SIMPLE_KEYWORD, "key");
        Node b = new Node(Node.SIMPLE_KEYWORD, "key");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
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
    }

    @Test
    public void testEqualsDifferentTypeOrValueOrNext() {
        Node n1 = new Node(Node.LITERAL, "v1");
        Node n2 = new Node(Node.SIMPLE_KEYWORD, "v1");
        Node n3 = new Node(Node.LITERAL, "v2");
        Node n4 = new Node(Node.LITERAL, "v1");
        n4.setNext(new Node(Node.LITERAL, "next"));

        assertFalse(n1.equals(n2)); // different type
        assertFalse(n1.equals(n3)); // different value
        assertFalse(n1.equals(n4)); // same type/value but different next
    }

    @Test
    public void testEqualsNullAndOtherClass() {
        Node n = new Node(Node.LITERAL, "x");
        assertFalse(n.equals(null));
        assertFalse(n.equals("some string"));
    }

    @Test
    public void testHashCodeConsistency() {
        Node n1 = new Node(Node.COMPOSITE_KEYWORD, "c");
        Node n2 = new Node(Node.COMPOSITE_KEYWORD, "c");
        assertEquals(n1.hashCode(), n2.hashCode());

        Node n3 = new Node(Node.COMPOSITE_KEYWORD, "different");
        assertNotEquals(n1.hashCode(), n3.hashCode());
    }

    @Test
    public void testPrintNextWhenNull() {
        Node n = new Node(Node.LITERAL, "x");
        assertEquals("", n.printNext());
    }

    @Test
    public void testPrintNextWhenPresent() {
        Node next = new Node(Node.LITERAL, "next");
        Node n = new Node(Node.LITERAL, "curr");
        n.setNext(next);
        // The printNext method concatenates " -> " with next.toString()
        String expectedPrefix = " -> ";
        assertTrue(n.printNext().startsWith(expectedPrefix));
        assertTrue(n.printNext().contains(next.toString()));
    }

    @Test
    public void testToStringLiteralWithoutNext() {
        Node n = new Node(Node.LITERAL, "hello");
        String s = n.toString();
        assertThat(s, startsWith("LITERAL(hello)"));
        assertThat(s, not(containsString("->")));
    }

    @Test
    public void testToStringLiteralWithNext() {
        Node next = new Node(Node.LITERAL, "world");
        Node n = new Node(Node.LITERAL, "hello");
        n.setNext(next);
        String s = n.toString();
        assertThat(s, startsWith("LITERAL(hello)"));
        assertThat(s, containsString(" -> "));
        assertThat(s, endsWith(next.toString()));
    }

    @Test
    public void testToStringNonLiteral() {
        Node n = new Node(Node.SIMPLE_KEYWORD, null);
        String s = n.toString();
        // For non‑LITERAL types the implementation falls back to Object.toString()
        assertThat(s, matchesPattern("ch\\.qos\\.logback\\.core\\.pattern\\.parser\\.Node@\\p{XDigit}+"));
    }

    @Test
    public void testToStringNonLiteralWithNext() {
        Node tail = new Node(Node.LITERAL, "tail");
        Node head = new Node(Node.COMPOSITE_KEYWORD, "head");
        head.setNext(tail);
        String s = head.toString();

        // head part should be Object.toString()
        assertThat(s, matchesPattern("ch\\.qos\\.logback\\.core\\.pattern\\.parser\\.Node@\\p{XDigit}+ -> LITERAL\\(tail\\)"));
    }
}
