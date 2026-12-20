package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    /* ----------------------------------------------------------------------
     * Public method signatures extracted from Node
     * ----------------------------------------------------------------------
     * public int getType()
     * public Object getValue()
     * public Node getNext()
     * public void setNext(Node next)
     * public boolean equals(Object o)
     * public int hashCode()
     * public String toString()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetTypeAndValue() {
        Node n = new Node(Node.LITERAL, "hello");
        assertEquals(Node.LITERAL, n.getType());
        assertEquals("hello", n.getValue());
    }

    @Test
    public void testGetNextAndSetNext() {
        Node first = new Node(Node.SIMPLE_KEYWORD, "first");
        Node second = new Node(Node.COMPOSITE_KEYWORD, "second");
        assertNull(first.getNext());

        first.setNext(second);
        assertSame(second, first.getNext());
    }

    @Test
    public void testEqualsSelf() {
        Node n = new Node(Node.LITERAL, "x");
        assertTrue(n.equals(n));
    }

    @Test
    public void testEqualsNull() {
        Node n = new Node(Node.LITERAL, "x");
        assertFalse(n.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Node n = new Node(Node.LITERAL, "x");
        assertFalse(n.equals("not a node"));
    }

    @Test
    public void testEqualsDifferentType() {
        Node a = new Node(Node.LITERAL, "x");
        Node b = new Node(Node.SIMPLE_KEYWORD, "x");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentValue() {
        Node a = new Node(Node.LITERAL, "x");
        Node b = new Node(Node.LITERAL, "y");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsBothNullValues() {
        Node a = new Node(Node.LITERAL, null);
        Node b = new Node(Node.LITERAL, null);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithNextChain() {
        Node a1 = new Node(Node.LITERAL, "a");
        Node a2 = new Node(Node.SIMPLE_KEYWORD, "b");
        a1.setNext(a2);

        Node b1 = new Node(Node.LITERAL, "a");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "b");
        b1.setNext(b2);

        assertTrue(a1.equals(b1));
        assertEquals(a1.hashCode(), b1.hashCode());

        // change the chain slightly
        Node c2 = new Node(Node.SIMPLE_KEYWORD, "c");
        b1.setNext(c2);
        assertFalse(a1.equals(b1));
    }

    @Test
    public void testHashCodeConsistency() {
        Node n1 = new Node(Node.LITERAL, "val");
        Node n2 = new Node(Node.LITERAL, "val");
        assertEquals(n1.hashCode(), n2.hashCode());

        Node n3 = new Node(Node.LITERAL, "different");
        assertNotEquals(n1.hashCode(), n3.hashCode());
    }

    @Test
    public void testToStringLiteralWithoutNext() {
        Node n = new Node(Node.LITERAL, "data");
        String s = n.toString();
        assertThat(s, startsWith("LITERAL(data)"));
        assertThat(s, not(containsString("->")));
    }

    @Test
    public void testToStringLiteralWithNullValue() {
        Node n = new Node(Node.LITERAL, null);
        String s = n.toString();
        assertThat(s, startsWith("LITERAL(null)"));
    }

    @Test
    public void testToStringNonLiteralWithoutNext() {
        Node n = new Node(Node.SIMPLE_KEYWORD, "kw");
        String s = n.toString();

        // default case delegates to Object.toString()
        assertThat(s, containsString(Node.class.getName()));
        // ensure it does not contain the LITERAL prefix
        assertThat(s, not(containsString("LITERAL")));
    }

    @Test
    public void testToStringWithNextChain() {
        Node head = new Node(Node.LITERAL, "head");
        Node tail = new Node(Node.SIMPLE_KEYWORD, "tail");
        head.setNext(tail);

        String s = head.toString();
        // should contain the head representation and then " -> " followed by tail's toString()
        assertThat(s, startsWith("LITERAL(head)"));
        assertThat(s, containsString(" -> "));
        assertThat(s, endsWith(tail.toString()));
    }

    @Test
    public void testPrintNextIndirectlyWhenNextIsNull() {
        Node n = new Node(Node.LITERAL, "solo");
        assertFalse(n.toString().contains(" -> "));
    }

    @Test
    public void testPrintNextIndirectlyWhenNextIsPresent() {
        Node n1 = new Node(Node.LITERAL, "first");
        Node n2 = new Node(Node.LITERAL, "second");
        n1.setNext(n2);
        String result = n1.toString();
        assertThat(result, containsString(" -> "));
        assertThat(result, endsWith(n2.toString()));
    }
}
