package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    /* --------------------------------------------------------------
     *  Extraction of public API
     * --------------------------------------------------------------
     * public int getType()
     * public Object getValue()
     * public Node getNext()
     * public void setNext(Node next)
     * public boolean equals(Object o)
     * public int hashCode()
     * public String toString()
     *
     * (The package‑private method printNext() is exercised indirectly via
     *  toString(), but we also test it through reflection for completeness.)
     * -------------------------------------------------------------- */

    // -----------------------------------------------------------------
    // Basic getters / setters
    // -----------------------------------------------------------------
    @Test
    public void testGetType_andGetValue() {
        Node literalNode = new Node(Node.LITERAL, "abc");
        assertEquals(Node.LITERAL, literalNode.getType());
        assertEquals("abc", literalNode.getValue());

        Node simpleKeywordNode = new Node(Node.SIMPLE_KEYWORD);
        assertEquals(Node.SIMPLE_KEYWORD, simpleKeywordNode.getType());
        assertNull(simpleKeywordNode.getValue());
    }

    @Test
    public void testNextGetterSetter() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        assertNull(first.getNext());

        first.setNext(second);
        assertSame(second, first.getNext());

        // chaining further
        Node third = new Node(Node.LITERAL, "third");
        second.setNext(third);
        assertSame(third, second.getNext());
        assertEquals(" -> " + third, third.printNext()); // printNext on leaf
    }

    // -----------------------------------------------------------------
    // equals() – basic contract and edge cases
    // -----------------------------------------------------------------
    @Test
    public void testEqualsSelf() {
        Node n = new Node(Node.LITERAL, "x");
        assertTrue(n.equals(n));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        Node n = new Node(Node.LITERAL, "x");
        assertFalse(n.equals(null));
        assertFalse(n.equals("not a node"));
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
    public void testEqualsWithNullValues() {
        Node n1 = new Node(Node.LITERAL, null);
        Node n2 = new Node(Node.LITERAL, null);
        assertTrue(n1.equals(n2));
    }

    @Test
    public void testEqualsWithNextChain() {
        // Build chain A: a1 -> a2 -> a3
        Node a1 = new Node(Node.LITERAL, "a1");
        Node a2 = new Node(Node.LITERAL, "a2");
        Node a3 = new Node(Node.LITERAL, "a3");
        a1.setNext(a2);
        a2.setNext(a3);

        // Build chain B: b1 -> b2 -> b3 (identical values)
        Node b1 = new Node(Node.LITERAL, "a1");
        Node b2 = new Node(Node.LITERAL, "a2");
        Node b3 = new Node(Node.LITERAL, "a3");
        b1.setNext(b2);
        b2.setNext(b3);

        assertTrue(a1.equals(b1));
        assertTrue(a2.equals(b2));
        assertTrue(a3.equals(b3));
    }

    @Test
    public void testEqualsDifferentNextChain() {
        Node a1 = new Node(Node.LITERAL, "a");
        Node a2 = new Node(Node.LITERAL, "b");
        a1.setNext(a2);

        Node b1 = new Node(Node.LITERAL, "a");
        // b1 has no next
        assertFalse(a1.equals(b1));
    }

    // -----------------------------------------------------------------
    // hashCode() – consistency with equals()
    // -----------------------------------------------------------------
    @Test
    public void testHashCodeConsistency() {
        Node n1 = new Node(Node.LITERAL, "value");
        Node n2 = new Node(Node.LITERAL, "value");
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // Different value => different hash (not required but likely)
        Node n3 = new Node(Node.LITERAL, "other");
        assertNotEquals(n1.hashCode(), n3.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        Node n1 = new Node(Node.LITERAL, null);
        Node n2 = new Node(Node.LITERAL, null);
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    // -----------------------------------------------------------------
    // printNext() – package‑private, exercised via reflection
    // -----------------------------------------------------------------
    @Test
    public void testPrintNextWhenNextIsNull() throws Exception {
        Node n = new Node(Node.LITERAL, "solo");
        // Use reflection because printNext() is package‑private
        java.lang.reflect.Method m = Node.class.getDeclaredMethod("printNext");
        m.setAccessible(true);
        String result = (String) m.invoke(n);
        assertEquals("", result);
    }

    @Test
    public void testPrintNextWhenNextIsPresent() throws Exception {
        Node n = new Node(Node.LITERAL, "head");
        Node next = new Node(Node.LITERAL, "tail");
        n.setNext(next);

        java.lang.reflect.Method m = Node.class.getDeclaredMethod("printNext");
        m.setAccessible(true);
        String result = (String) m.invoke(n);
        assertEquals(" -> " + next, result);
    }

    // -----------------------------------------------------------------
    // toString() – LITERAL handling and fallback for other types
    // -----------------------------------------------------------------
    @Test
    public void testToStringLiteral() {
        Node n = new Node(Node.LITERAL, "hello");
        String expected = "LITERAL(hello)";
        assertEquals(expected, n.toString());

        // with a next node
        Node next = new Node(Node.LITERAL, "world");
        n.setNext(next);
        String expectedWithNext = expected + " -> " + next;
        assertEquals(expectedWithNext, n.toString());
    }

    @Test
    public void testToStringNonLiteral() {
        Node n = new Node(Node.SIMPLE_KEYWORD, "kw");
        // For non‑LITERAL the implementation falls back to Object.toString()
        // which yields something like ch.qos.logback.core.pattern.parser.Node@<hash>
        String result = n.toString();
        assertThat(result, startsWith("ch.qos.logback.core.pattern.parser.Node@"));
        // No extra “ -> ” because next is null
        assertFalse(result.contains("->"));
    }

    @Test
    public void testToStringNonLiteralWithNext() {
        Node n = new Node(Node.COMPOSITE_KEYWORD, null);
        Node next = new Node(Node.LITERAL, "next");
        n.setNext(next);

        String result = n.toString();
        // The prefix part must be the default Object.toString()
        assertThat(result, startsWith("ch.qos.logback.core.pattern.parser.Node@"));
        // The tail must be the representation of the next node (including its own "LITERAL")
        assertThat(result, containsString(" -> " + next.toString()));
    }
}
