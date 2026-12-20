package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    @Test
    public void testConstructorAndGetters() {
        Node node = new Node(Node.SIMPLE_KEYWORD, "foo");
        assertEquals(Node.SIMPLE_KEYWORD, node.getType());
        assertEquals("foo", node.getValue());
        assertNull(node.getNext());
    }

    @Test
    public void testNextLinkingAndPrintNext() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.COMPOSITE_KEYWORD, "second");

        first.setNext(second);
        assertSame(second, first.getNext());

        // printNext should show the arrow and the second node's toString()
        String expectedPrint = " -> " + second.toString();
        assertEquals(expectedPrint, first.printNext());

        // toString of the first node should contain its own representation followed by the printNext string
        String firstString = first.toString();
        assertThat(firstString, containsString("LITERAL(first)"));
        assertThat(firstString, endsWith(expectedPrint));
    }

    @Test
    public void testEqualsSameObject() {
        Node node = new Node(Node.LITERAL, "same");
        assertTrue(node.equals(node));
    }

    @Test
    public void testEqualsDifferentObjectSameData() {
        Node a = new Node(Node.SIMPLE_KEYWORD, "value");
        Node b = new Node(Node.SIMPLE_KEYWORD, "value");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWithNullValue() {
        Node a = new Node(Node.COMPOSITE_KEYWORD, null);
        Node b = new Node(Node.COMPOSITE_KEYWORD, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsDifferentType() {
        Node a = new Node(Node.LITERAL, "x");
        Node b = new Node(Node.SIMPLE_KEYWORD, "x");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentValue() {
        Node a = new Node(Node.SIMPLE_KEYWORD, "a");
        Node b = new Node(Node.SIMPLE_KEYWORD, "b");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentNext() {
        Node a = new Node(Node.LITERAL, "head");
        Node b = new Node(Node.LITERAL, "head");
        Node nextA = new Node(Node.SIMPLE_KEYWORD, "nextA");
        Node nextB = new Node(Node.SIMPLE_KEYWORD, "nextB");
        a.setNext(nextA);
        b.setNext(nextB);
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsChainEquality() {
        // Build a chain: n1 -> n2 -> n3
        Node n3a = new Node(Node.SIMPLE_KEYWORD, "c");
        Node n2a = new Node(Node.LITERAL, "b");
        n2a.setNext(n3a);
        Node n1a = new Node(Node.COMPOSITE_KEYWORD, "a");
        n1a.setNext(n2a);

        // Build an identical chain
        Node n3b = new Node(Node.SIMPLE_KEYWORD, "c");
        Node n2b = new Node(Node.LITERAL, "b");
        n2b.setNext(n3b);
        Node n1b = new Node(Node.COMPOSITE_KEYWORD, "a");
        n1b.setNext(n2b);

        assertTrue(n1a.equals(n1b));
        assertTrue(n2a.equals(n2b));
        assertTrue(n3a.equals(n3b));
    }

    @Test
    public void testHashCodeConsistency() {
        Node a = new Node(Node.SIMPLE_KEYWORD, "hash");
        Node b = new Node(Node.SIMPLE_KEYWORD, "hash");
        assertEquals(a.hashCode(), b.hashCode());

        // Changing type should change hash code
        Node c = new Node(Node.LITERAL, "hash");
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testToStringLiteralWithoutNext() {
        Node node = new Node(Node.LITERAL, "value");
        String str = node.toString();
        assertThat(str, startsWith("LITERAL(value)"));
        assertThat(str, not(containsString("->")));
    }

    @Test
    public void testToStringLiteralWithNext() {
        Node head = new Node(Node.LITERAL, "head");
        Node tail = new Node(Node.SIMPLE_KEYWORD, "tail");
        head.setNext(tail);

        String result = head.toString();

        // Verify the head part
        assertThat(result, startsWith("LITERAL(head)"));
        // Verify that the arrow and the tail's default toString appear
        assertThat(result, containsString(" -> "));
        assertThat(result, containsString(tail.toString()));
    }

    @Test
    public void testToStringNonLiteral() {
        Node node = new Node(Node.SIMPLE_KEYWORD, "nonLiteral");
        String str = node.toString();
        // The default Object.toString format is classname@hexhash
        assertThat(str, startsWith(Node.class.getName() + "@"));
        // No LITERAL prefix
        assertThat(str, not(containsString("LITERAL")));
    }

    @Test
    public void testPrintNextWhenNull() {
        Node node = new Node(Node.LITERAL, "solo");
        assertEquals("", node.printNext());
    }

    @Test
    public void testPrintNextWhenNotNull() {
        Node node = new Node(Node.LITERAL, "first");
        Node next = new Node(Node.SIMPLE_KEYWORD, "second");
        node.setNext(next);
        assertEquals(" -> " + next.toString(), node.printNext());
    }
}
