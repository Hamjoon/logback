package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    /* ----------------------------------------------------------------------
     * List of public methods (signatures)
     * ----------------------------------------------------------------------
     * public int getType()
     * public Object getValue()
     * public Node getNext()
     * public void setNext(Node next)
     * public boolean equals(Object o)
     * public int hashCode()
     * public String toString()
     */

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testGetTypeAndGetValue_WithValue() {
        Node node = new Node(Node.LITERAL, "hello");
        assertEquals(Node.LITERAL, node.getType());
        assertEquals("hello", node.getValue());
    }

    @Test
    public void testGetTypeAndGetValue_WithoutValue() {
        Node node = new Node(Node.SIMPLE_KEYWORD);
        assertEquals(Node.SIMPLE_KEYWORD, node.getType());
        assertNull(node.getValue());
    }

    @Test
    public void testNextLinkage() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        first.setNext(second);
        assertSame(second, first.getNext());
        // also verify that second's next is still null
        assertNull(second.getNext());
    }

    @Test
    public void testEquals_SameInstance() {
        Node node = new Node(Node.COMPOSITE_KEYWORD, 123);
        assertTrue(node.equals(node));
    }

    @Test
    public void testEquals_Null() {
        Node node = new Node(Node.LITERAL, "x");
        assertFalse(node.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        Node node = new Node(Node.LITERAL, "x");
        assertFalse(node.equals("some string"));
    }

    @Test
    public void testEquals_SameContent_NoNext() {
        Node a = new Node(Node.LITERAL, "same");
        Node b = new Node(Node.LITERAL, "same");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEquals_DifferentType() {
        Node a = new Node(Node.LITERAL, "same");
        Node b = new Node(Node.SIMPLE_KEYWORD, "same");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_DifferentValue() {
        Node a = new Node(Node.LITERAL, "a");
        Node b = new Node(Node.LITERAL, "b");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_WithNextChain() {
        Node a1 = new Node(Node.LITERAL, "head");
        Node a2 = new Node(Node.SIMPLE_KEYWORD, "mid");
        Node a3 = new Node(Node.COMPOSITE_KEYWORD, "tail");
        a1.setNext(a2);
        a2.setNext(a3);

        Node b1 = new Node(Node.LITERAL, "head");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "mid");
        Node b3 = new Node(Node.COMPOSITE_KEYWORD, "tail");
        b1.setNext(b2);
        b2.setNext(b3);

        assertTrue(a1.equals(b1));
        // verify deep equality also works for the tail node directly
        assertTrue(a3.equals(b3));
    }

    @Test
    public void testEquals_DifferentNextChain() {
        Node a1 = new Node(Node.LITERAL, "head");
        Node a2 = new Node(Node.SIMPLE_KEYWORD, "mid");
        a1.setNext(a2);

        Node b1 = new Node(Node.LITERAL, "head");
        // b1 has no next node
        assertFalse(a1.equals(b1));
    }

    @Test
    public void testHashCode_ConsistentWithEquals() {
        Node a = new Node(Node.LITERAL, "value");
        Node b = new Node(Node.LITERAL, "value");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        Node c = new Node(Node.LITERAL, "different");
        assertNotEquals(a, c);
        // hashCodes may collide, but we assert they are *usually* different
        assertThat(c.hashCode(), not(equalTo(a.hashCode())));
    }

    @Test
    public void testToString_LiteralWithNext() {
        Node head = new Node(Node.LITERAL, "foo");
        Node tail = new Node(Node.SIMPLE_KEYWORD, "bar");
        head.setNext(tail);

        String str = head.toString();
        // Expected pattern: LITERAL(foo) -> ch.qos.logback.core.pattern.parser.Node@<hash>
        assertThat(str, startsWith("LITERAL(foo) -> "));
        // Ensure the tail's default Object.toString() appears after the arrow
        assertThat(str, containsString(tail.toString()));
    }

    @Test
    public void testToString_LiteralWithoutNext() {
        Node node = new Node(Node.LITERAL, "solo");
        assertEquals("LITERAL(solo)", node.toString());
    }

    @Test
    public void testToString_NonLiteralType() {
        Node node = new Node(Node.SIMPLE_KEYWORD, "kw");
        // For non‑literal types the implementation falls back to super.toString()
        String expectedPrefix = node.getClass().getName() + "@";
        assertThat(node.toString(), startsWith(expectedPrefix));
        // No arrow should be present because next is null
        assertFalse(node.toString().contains("->"));
    }

    // ----------------------------------------------------------------------
    // Edge case & exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testEquals_WithNullValues() {
        Node a = new Node(Node.LITERAL, null);
        Node b = new Node(Node.LITERAL, null);
        assertTrue(a.equals(b));
        // Different type but null values should still be false
        Node c = new Node(Node.SIMPLE_KEYWORD, null);
        assertFalse(a.equals(c));
    }

    @Test
    public void testSetNext_NullAndReplace() {
        Node node = new Node(Node.LITERAL, "x");
        Node next1 = new Node(Node.LITERAL, "y");
        node.setNext(next1);
        assertSame(next1, node.getNext());

        // replace with another node
        Node next2 = new Node(Node.LITERAL, "z");
        node.setNext(next2);
        assertSame(next2, node.getNext());

        // finally set to null
        node.setNext(null);
        assertNull(node.getNext());
    }

    @Test
    public void testEquals_DeepRecursiveStructure() {
        // Create a cyclic structure: a -> b -> a
        Node a = new Node(Node.LITERAL, "a");
        Node b = new Node(Node.LITERAL, "b");
        a.setNext(b);
        b.setNext(a); // creates a cycle

        // Equality must handle recursion without StackOverflowError.
        // According to the implementation, equals will also recurse infinitely,
        // so we assert that calling equals on a cyclic structure throws StackOverflowError.
        try {
            a.equals(a);
            fail("Expected StackOverflowError due to recursive equals on cyclic list");
        } catch (StackOverflowError expected) {
            // expected behaviour
        }
    }

    @Test
    public void testHashCode_StableAcrossCalls() {
        Node node = new Node(Node.LITERAL, "stable");
        int first = node.hashCode();
        int second = node.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testToString_WithUnexpectedTypeValue() {
        // Use a type value not defined by the constants
        int unknownType = 99;
        Node node = new Node(unknownType, "mystery");
        // Since the switch defaults to super.toString(), we expect that pattern.
        String expectedPrefix = node.getClass().getName() + "@";
        assertThat(node.toString(), startsWith(expectedPrefix));
    }
}
