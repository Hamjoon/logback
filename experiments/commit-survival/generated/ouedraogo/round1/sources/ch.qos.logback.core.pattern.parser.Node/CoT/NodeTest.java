package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    // -------------------------------------------------------------------------
    // 1. List of public methods (including signatures)
    // -------------------------------------------------------------------------
    // public int getType()
    // public Object getValue()
    // public Node getNext()
    // public void setNext(Node next)
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // 2. Basic test cases for each public method
    // -------------------------------------------------------------------------

    @Test
    public void testGetters() {
        Node node = new Node(Node.LITERAL, "testValue");
        assertEquals(Node.LITERAL, node.getType());
        assertEquals("testValue", node.getValue());
        assertNull(node.getNext());
    }

    @Test
    public void testSetNextAndGetNext() {
        Node first = new Node(Node.SIMPLE_KEYWORD);
        Node second = new Node(Node.COMPOSITE_KEYWORD);
        first.setNext(second);
        assertSame(second, first.getNext());
    }

    @Test
    public void testEqualsSelf() {
        Node node = new Node(Node.LITERAL, "self");
        assertTrue(node.equals(node));
    }

    @Test
    public void testEqualsNull() {
        Node node = new Node(Node.LITERAL, "nullTest");
        assertFalse(node.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Node node = new Node(Node.LITERAL, "diffClass");
        assertFalse(node.equals("I am a String"));
    }

    @Test
    public void testEqualsSameAttributesNoNext() {
        Node n1 = new Node(Node.LITERAL, "value");
        Node n2 = new Node(Node.LITERAL, "value");
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));
    }

    @Test
    public void testEqualsDifferentValue() {
        Node n1 = new Node(Node.LITERAL, "value1");
        Node n2 = new Node(Node.LITERAL, "value2");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsWithNextChain() {
        Node a1 = new Node(Node.LITERAL, "a");
        Node b1 = new Node(Node.LITERAL, "b");
        a1.setNext(b1);

        Node a2 = new Node(Node.LITERAL, "a");
        Node b2 = new Node(Node.LITERAL, "b");
        a2.setNext(b2);

        assertTrue(a1.equals(a2));
        assertTrue(b1.equals(b2));
    }

    @Test
    public void testEqualsWithDifferentNext() {
        Node a1 = new Node(Node.LITERAL, "a");
        Node b1 = new Node(Node.LITERAL, "b");
        a1.setNext(b1);

        Node a2 = new Node(Node.LITERAL, "a");
        Node c2 = new Node(Node.LITERAL, "c");
        a2.setNext(c2);

        assertFalse(a1.equals(a2));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        Node n1 = new Node(Node.LITERAL, "hash");
        Node n2 = new Node(Node.LITERAL, "hash");
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCodeDifferentValues() {
        Node n1 = new Node(Node.LITERAL, "hash1");
        Node n2 = new Node(Node.LITERAL, "hash2");
        assertNotEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testToStringLiteralNoNext() {
        Node node = new Node(Node.LITERAL, "abc");
        assertEquals("LITERAL(abc)", node.toString());
    }

    @Test
    public void testToStringLiteralWithNext() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        first.setNext(second);
        // Expected: "LITERAL(first) -> LITERAL(second)"
        assertEquals("LITERAL(first) -> LITERAL(second)", first.toString());
    }

    @Test
    public void testToStringNonLiteral() {
        Node node = new Node(Node.SIMPLE_KEYWORD);
        String s = node.toString();
        // The default Object.toString format is "ClassName@hexHash"
        assertThat(s, startsWith("ch.qos.logback.core.pattern.parser.Node@"));
        // No next, so nothing should be appended after the default representation
        assertThat(s, not(containsString("->")));
    }

    @Test
    public void testToStringLiteralWithNullValue() {
        Node node = new Node(Node.LITERAL, null);
        assertEquals("LITERAL(null)", node.toString());
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case / exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testEqualsWhenBothValuesAreNull() {
        Node n1 = new Node(Node.LITERAL, null);
        Node n2 = new Node(Node.LITERAL, null);
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEqualsWhenOneValueIsNull() {
        Node n1 = new Node(Node.LITERAL, null);
        Node n2 = new Node(Node.LITERAL, "notNull");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testSetNextToNullRemovesLink() {
        Node first = new Node(Node.LITERAL, "x");
        Node second = new Node(Node.LITERAL, "y");
        first.setNext(second);
        assertNotNull(first.getNext());
        first.setNext(null);
        assertNull(first.getNext());
    }

    @Test(expected = StackOverflowError.class)
    public void testEqualsOnCyclicStructureCausesStackOverflow() {
        // Build a simple two‑node cycle: a -> b -> a
        Node a = new Node(Node.LITERAL, "cycle");
        Node b = new Node(Node.LITERAL, "cycle");
        a.setNext(b);
        b.setNext(a);

        // Build an identical cycle to compare against
        Node c = new Node(Node.LITERAL, "cycle");
        Node d = new Node(Node.LITERAL, "cycle");
        c.setNext(d);
        d.setNext(c);

        // This call will recurse indefinitely leading to StackOverflowError
        a.equals(c);
    }

    // -------------------------------------------------------------------------
    // 4. Additional sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void testPrintNextIsUsedInToString() {
        Node node = new Node(Node.LITERAL, "head");
        Node next = new Node(Node.LITERAL, "tail");
        node.setNext(next);
        String result = node.toString();
        // Verify that the arrow and the next node representation appear exactly once
        assertEquals("LITERAL(head) -> LITERAL(tail)", result);
    }
}
