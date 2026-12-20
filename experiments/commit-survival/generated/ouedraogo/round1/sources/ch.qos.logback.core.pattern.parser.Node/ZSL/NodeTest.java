package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NodeTest {

    @Test
    public void testConstructorAndGetters() {
        Node n = new Node(Node.LITERAL, "hello");
        assertEquals(Node.LITERAL, n.getType());
        assertEquals("hello", n.getValue());
        assertNull(n.getNext());
    }

    @Test
    public void testSetNextAndGetNext() {
        Node first = new Node(Node.SIMPLE_KEYWORD, "first");
        Node second = new Node(Node.COMPOSITE_KEYWORD, "second");
        first.setNext(second);
        assertSame(second, first.getNext());

        // chaining further
        Node third = new Node(Node.LITERAL, "third");
        second.setNext(third);
        assertSame(third, second.getNext());
        assertSame(second, first.getNext());
    }

    @Test
    public void testEqualsReflexiveSymmetricTransitive() {
        Node n1 = new Node(Node.LITERAL, "value");
        Node n2 = new Node(Node.LITERAL, "value");
        Node n3 = new Node(Node.LITERAL, "value");

        // reflexive
        assertTrue(n1.equals(n1));

        // symmetric
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));

        // transitive
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n3));
        assertTrue(n1.equals(n3));
    }

    @Test
    public void testEqualsWithDifferentProperties() {
        Node base = new Node(Node.LITERAL, "base");

        // different type
        Node diffType = new Node(Node.SIMPLE_KEYWORD, "base");
        assertFalse(base.equals(diffType));

        // different value
        Node diffValue = new Node(Node.LITERAL, "other");
        assertFalse(base.equals(diffValue));

        // different next chain
        Node withNext = new Node(Node.LITERAL, "base");
        withNext.setNext(new Node(Node.LITERAL, "next"));
        assertFalse(base.equals(withNext));

        // both have null values
        Node nullValue1 = new Node(Node.LITERAL, null);
        Node nullValue2 = new Node(Node.LITERAL, null);
        assertTrue(nullValue1.equals(nullValue2));
    }

    @Test
    public void testEqualsAgainstNullAndOtherClass() {
        Node n = new Node(Node.LITERAL, "test");
        assertFalse(n.equals(null));
        assertFalse(n.equals("some string"));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        Node a = new Node(Node.LITERAL, "hash");
        Node b = new Node(Node.LITERAL, "hash");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        Node c = new Node(Node.LITERAL, "different");
        assertNotEquals(a, c);
        // hash codes may collide by chance, but we expect them to differ for this simple case
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testPrintNextWhenNullAndWhenPresent() {
        Node n = new Node(Node.LITERAL, "start");
        assertEquals("", n.printNext());

        Node next = new Node(Node.LITERAL, "next");
        n.setNext(next);
        String expected = " -> " + next.toString();
        assertEquals(expected, n.printNext());
    }

    @Test
    public void testToStringForLiteralWithoutNext() {
        Node n = new Node(Node.LITERAL, "abc");
        String s = n.toString();
        assertThat(s, Matchers.startsWith("LITERAL(abc)"));
        assertFalse(s.contains("->"));
    }

    @Test
    public void testToStringForLiteralWithNext() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        first.setNext(second);
        String s = first.toString();

        // Should contain the literal representation of the first node
        assertThat(s, Matchers.startsWith("LITERAL(first)"));
        // Should contain the arrow and the second node's toString representation
        assertThat(s, Matchers.containsString(" -> "));
        assertThat(s, Matchers.endsWith(second.toString()));
    }

    @Test
    public void testToStringForNonLiteralType() {
        Node n = new Node(Node.SIMPLE_KEYWORD, "kw");
        String s = n.toString();

        // For non‑LITERAL types, toString falls back to Object.toString()
        assertThat(s, Matchers.startsWith(Node.class.getName() + "@"));
        // No LITERAL prefix should be present
        assertFalse(s.contains("LITERAL"));
    }

    @Test
    public void testToStringWithNullValue() {
        Node n = new Node(Node.LITERAL, null);
        String s = n.toString();
        assertThat(s, Matchers.startsWith("LITERAL(null)"));
    }
}
