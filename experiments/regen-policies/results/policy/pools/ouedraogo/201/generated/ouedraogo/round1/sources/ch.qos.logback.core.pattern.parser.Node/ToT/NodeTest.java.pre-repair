package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    // -----------------------------------------------------------------
    //  getType() / getValue()
    // -----------------------------------------------------------------
    @Test
    public void testGetTypeAndValue() {
        Node n = new Node(Node.LITERAL, "abc");
        assertEquals(Node.LITERAL, n.getType());
        assertEquals("abc", n.getValue());
    }

    @Test
    public void testGetTypeAndNullValue() {
        Node n = new Node(Node.SIMPLE_KEYWORD);
        assertEquals(Node.SIMPLE_KEYWORD, n.getType());
        assertNull(n.getValue());
    }

    // -----------------------------------------------------------------
    //  setNext() / getNext()
    // -----------------------------------------------------------------
    @Test
    public void testSetAndGetNext() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        first.setNext(second);
        assertSame(second, first.getNext());
    }

    @Test
    public void testGetNextWhenNull() {
        Node n = new Node(Node.COMPOSITE_KEYWORD);
        assertNull(n.getNext());
    }

    // -----------------------------------------------------------------
    //  equals(Object)
    // -----------------------------------------------------------------
    @Test
    public void testEqualsSameInstance() {
        Node n = new Node(Node.LITERAL, "x");
        assertTrue(n.equals(n));
    }

    @Test
    public void testEqualsWithIdenticalStructure() {
        Node a1 = new Node(Node.LITERAL, "a");
        Node b1 = new Node(Node.SIMPLE_KEYWORD, "b");
        a1.setNext(b1);

        Node a2 = new Node(Node.LITERAL, "a");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "b");
        a2.setNext(b2);

        assertTrue(a1.equals(a2));
        assertTrue(b1.equals(b2));
    }

    @Test
    public void testEqualsDifferentType() {
        Node n1 = new Node(Node.LITERAL, "x");
        Node n2 = new Node(Node.SIMPLE_KEYWORD, "x");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentValue() {
        Node n1 = new Node(Node.LITERAL, "x");
        Node n2 = new Node(Node.LITERAL, "y");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentNext() {
        Node n1 = new Node(Node.LITERAL, "x");
        Node n2 = new Node(Node.LITERAL, "x");
        n1.setNext(new Node(Node.LITERAL, "next1"));
        n2.setNext(new Node(Node.LITERAL, "next2"));
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsBothNullValues() {
        Node n1 = new Node(Node.SIMPLE_KEYWORD, null);
        Node n2 = new Node(Node.SIMPLE_KEYWORD, null);
        assertTrue(n1.equals(n2));
    }

    @Test
    public void testEqualsWithNonNodeObject() {
        Node n = new Node(Node.LITERAL, "x");
        assertFalse(n.equals("not a node"));
    }

    @Test
    public void testEqualsWithNull() {
        Node n = new Node(Node.LITERAL, "x");
        assertFalse(n.equals(null));
    }

    // -----------------------------------------------------------------
    //  hashCode()
    // -----------------------------------------------------------------
    @Test
    public void testHashCodeConsistencyWithEquals() {
        Node n1 = new Node(Node.LITERAL, "same");
        Node n2 = new Node(Node.LITERAL, "same");
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenValueDiffers() {
        Node n1 = new Node(Node.LITERAL, "a");
        Node n2 = new Node(Node.LITERAL, "b");
        assertNotEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCodeWhenValueIsNull() {
        Node n1 = new Node(Node.SIMPLE_KEYWORD, null);
        Node n2 = new Node(Node.SIMPLE_KEYWORD, null);
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    // -----------------------------------------------------------------
    //  toString()
    // -----------------------------------------------------------------
    @Test
    public void testToStringLiteralWithoutNext() {
        Node n = new Node(Node.LITERAL, 123);
        assertEquals("LITERAL(123)", n.toString());
    }

    @Test
    public void testToStringLiteralWithNext() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        first.setNext(second);
        String expected = "LITERAL(first) -> " + second.toString();
        assertEquals(expected, first.toString());
    }

    @Test
    public void testToStringNonLiteralUsesObjectToString() {
        Node n = new Node(Node.SIMPLE_KEYWORD, "kw");
        String str = n.toString();
        // Should contain the default Object toString (class name + '@' + hashcode)
        assertThat(str, startsWith(ch.qos.logback.core.pattern.parser.Node.class.getName() + "@"));
        // No LITERAL prefix should be present
        assertThat(str, not(containsString("LITERAL(")));
    }

    @Test
    public void testToStringNonLiteralWithNext() {
        Node first = new Node(Node.SIMPLE_KEYWORD, "kw1");
        Node second = new Node(Node.LITERAL, "next");
        first.setNext(second);
        String str = first.toString();
        assertThat(str, containsString(" -> "));
        assertThat(str, endsWith(second.toString()));
    }

    // -----------------------------------------------------------------
    //  printNext() – package‑private, but accessible in same package
    // -----------------------------------------------------------------
    @Test
    public void testPrintNextWhenNextIsPresent() {
        Node n = new Node(Node.LITERAL, "head");
        Node next = new Node(Node.LITERAL, "tail");
        n.setNext(next);
        assertEquals(" -> " + next, n.printNext());
    }

    @Test
    public void testPrintNextWhenNextIsNull() {
        Node n = new Node(Node.LITERAL, "solo");
        assertEquals("", n.printNext());
    }
}
