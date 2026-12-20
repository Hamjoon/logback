package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    // -----------------------------------------------------------------------
    // Constructor and basic getters
    // -----------------------------------------------------------------------
    @Test
    public void testConstructorAndGetters() {
        Node node = new Node(Node.LITERAL, "testValue");
        assertEquals(Node.LITERAL, node.getType());
        assertEquals("testValue", node.getValue());
        assertNull(node.getNext());
    }

    @Test
    public void testConstructorWithoutValue() {
        Node node = new Node(Node.SIMPLE_KEYWORD);
        assertEquals(Node.SIMPLE_KEYWORD, node.getType());
        assertNull(node.getValue());
        assertNull(node.getNext());
    }

    // -----------------------------------------------------------------------
    // setNext / getNext
    // -----------------------------------------------------------------------
    @Test
    public void testSetAndGetNext() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.COMPOSITE_KEYWORD, "second");
        first.setNext(second);
        assertSame(second, first.getNext());
    }

    // -----------------------------------------------------------------------
    // equals() contract
    // -----------------------------------------------------------------------
    @Test
    public void testEqualsSameInstance() {
        Node node = new Node(Node.LITERAL, "same");
        assertTrue(node.equals(node));
    }

    @Test
    public void testEqualsNull() {
        Node node = new Node(Node.LITERAL, "value");
        assertFalse(node.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Node node = new Node(Node.LITERAL, "value");
        assertFalse(node.equals("some string"));
    }

    @Test
    public void testEqualsDifferentType() {
        Node a = new Node(Node.LITERAL, "value");
        Node b = new Node(Node.SIMPLE_KEYWORD, "value");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentValue() {
        Node a = new Node(Node.LITERAL, "value1");
        Node b = new Node(Node.LITERAL, "value2");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsNullValueVsNonNull() {
        Node a = new Node(Node.LITERAL, null);
        Node b = new Node(Node.LITERAL, "notNull");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsBothNullValues() {
        Node a = new Node(Node.LITERAL, null);
        Node b = new Node(Node.LITERAL, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsWithNextChainEqual() {
        Node a1 = new Node(Node.LITERAL, "head");
        Node a2 = new Node(Node.SIMPLE_KEYWORD, "next");
        a1.setNext(a2);

        Node b1 = new Node(Node.LITERAL, "head");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "next");
        b1.setNext(b2);

        assertTrue(a1.equals(b1));
        // also check symmetry
        assertTrue(b1.equals(a1));
    }

    @Test
    public void testEqualsWithNextChainDifferent() {
        Node a1 = new Node(Node.LITERAL, "head");
        Node a2 = new Node(Node.SIMPLE_KEYWORD, "nextA");
        a1.setNext(a2);

        Node b1 = new Node(Node.LITERAL, "head");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "nextB");
        b1.setNext(b2);

        assertFalse(a1.equals(b1));
    }

    // -----------------------------------------------------------------------
    // hashCode consistency with equals
    // -----------------------------------------------------------------------
    @Test
    public void testHashCodeEquality() {
        Node a = new Node(Node.LITERAL, "value");
        Node b = new Node(Node.LITERAL, "value");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentType() {
        Node a = new Node(Node.LITERAL, "value");
        Node b = new Node(Node.SIMPLE_KEYWORD, "value");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        Node a = new Node(Node.LITERAL, null);
        Node b = new Node(Node.LITERAL, null);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    // -----------------------------------------------------------------------
    // printNext()
    // -----------------------------------------------------------------------
    @Test
    public void testPrintNextWhenNull() {
        Node node = new Node(Node.LITERAL, "solo");
        assertEquals("", node.printNext());
    }

    @Test
    public void testPrintNextWhenPresent() {
        Node head = new Node(Node.LITERAL, "head");
        Node tail = new Node(Node.SIMPLE_KEYWORD, "tail");
        head.setNext(tail);
        String result = head.printNext();
        assertThat(result, startsWith(" -> "));
        assertThat(result, containsString(tail.toString()));
    }

    // -----------------------------------------------------------------------
    // toString()
    // -----------------------------------------------------------------------
    @Test
    public void testToStringLiteralWithoutNext() {
        Node node = new Node(Node.LITERAL, "abc");
        assertEquals("LITERAL(abc)", node.toString());
    }

    @Test
    public void testToStringLiteralWithNullValue() {
        Node node = new Node(Node.LITERAL, null);
        assertEquals("LITERAL(null)", node.toString());
    }

    @Test
    public void testToStringLiteralWithNext() {
        Node head = new Node(Node.LITERAL, "head");
        Node next = new Node(Node.LITERAL, "next");
        head.setNext(next);
        String s = head.toString();
        assertThat(s, startsWith("LITERAL(head)"));
        assertThat(s, containsString(" -> "));
        assertThat(s, endsWith(next.toString()));
    }

    @Test
    public void testToStringNonLiteral() {
        Node node = new Node(Node.SIMPLE_KEYWORD, "kw");
        String s = node.toString();

        // The default Object.toString() format is "<className>@<hexHash>"
        // We verify it contains the class name and an '@' character.
        assertThat(s, both(containsString(Node.class.getName()))
                         .and(containsString("@")));

        // Ensure it does NOT contain the LITERAL marker.
        assertThat(s, not(containsString("LITERAL(")));
    }

    @Test
    public void testToStringNonLiteralWithNext() {
        Node head = new Node(Node.COMPOSITE_KEYWORD, "comp");
        Node tail = new Node(Node.LITERAL, "tail");
        head.setNext(tail);
        String s = head.toString();

        // Verify the prefix is the default Object.toString()
        assertThat(s, both(containsString(Node.class.getName()))
                         .and(containsString("@")));

        // Verify the chain part is appended.
        assertThat(s, containsString(" -> "));
        assertThat(s, endsWith(tail.toString()));
    }
}
