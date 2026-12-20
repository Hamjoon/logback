package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link Node}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and getters</li>
 *   <li>Link handling via {@code setNext}/{@code getNext}</li>
 *   <li>Equality contract (reflexive, symmetric, transitive, null handling, type/value/next differences)</li>
 *   <li>{@code hashCode} consistency with {@code equals}</li>
 *   <li>{@code printNext} behaviour for null and non‑null next nodes</li>
 *   <li>{@code toString} for literal and non‑literal node types, including the concatenated next representation</li>
 * </ul>
 */
public class NodeTest {

    // ----------------------------------------------------------------------
    // Construction & basic getters
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorWithoutValue() {
        Node node = new Node(Node.LITERAL);
        assertEquals(Node.LITERAL, node.getType());
        assertNull(node.getValue());
        assertNull(node.getNext());
    }

    @Test
    public void testConstructorWithValue() {
        String payload = "sample";
        Node node = new Node(Node.LITERAL, payload);
        assertEquals(Node.LITERAL, node.getType());
        assertEquals(payload, node.getValue());
        assertNull(node.getNext());
    }

    // ----------------------------------------------------------------------
    // Next‑node handling
    // ----------------------------------------------------------------------
    @Test
    public void testSetAndGetNext() {
        Node first = new Node(Node.SIMPLE_KEYWORD, "first");
        Node second = new Node(Node.COMPOSITE_KEYWORD, "second");
        first.setNext(second);
        assertSame(second, first.getNext());
    }

    @Test
    public void testPrintNextWhenNull() {
        Node node = new Node(Node.LITERAL, "x");
        assertEquals("", node.printNext());
    }

    @Test
    public void testPrintNextWhenPresent() {
        Node head = new Node(Node.LITERAL, "head");
        Node tail = new Node(Node.LITERAL, "tail");
        head.setNext(tail);
        String expected = " -> " + tail.toString();
        assertEquals(expected, head.printNext());
    }

    // ----------------------------------------------------------------------
    // Equality contract
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        Node node = new Node(Node.LITERAL, "value");
        assertTrue(node.equals(node));
    }

    @Test
    public void testEqualsSymmetric() {
        Node a = new Node(Node.LITERAL, "v");
        Node b = new Node(Node.LITERAL, "v");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        Node a = new Node(Node.LITERAL, "v");
        Node b = new Node(Node.LITERAL, "v");
        Node c = new Node(Node.LITERAL, "v");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsNullAndOtherClass() {
        Node node = new Node(Node.LITERAL);
        assertFalse(node.equals(null));
        assertFalse(node.equals("some string"));
    }

    @Test
    public void testEqualsDifferentType() {
        Node a = new Node(Node.LITERAL, "v");
        Node b = new Node(Node.SIMPLE_KEYWORD, "v");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentValue() {
        Node a = new Node(Node.LITERAL, "v1");
        Node b = new Node(Node.LITERAL, "v2");
        assertFalse(a.equals(b));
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
    }

    @Test
    public void testEqualsDifferentNextChain() {
        Node leaf1 = new Node(Node.LITERAL, "leaf1");
        Node leaf2 = new Node(Node.LITERAL, "leaf2");
        Node head1 = new Node(Node.SIMPLE_KEYWORD, "head");
        Node head2 = new Node(Node.SIMPLE_KEYWORD, "head");
        head1.setNext(leaf1);
        head2.setNext(leaf2);
        assertFalse(head1.equals(head2));
    }

    // ----------------------------------------------------------------------
    // hashCode consistency
    // ----------------------------------------------------------------------
    @Test
    public void testHashCodeConsistencyWithEquals() {
        Node a = new Node(Node.LITERAL, "same");
        Node b = new Node(Node.LITERAL, "same");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenValueDiffers() {
        Node a = new Node(Node.LITERAL, "v1");
        Node b = new Node(Node.LITERAL, "v2");
        // Not required to be different, but very likely; we check inequality of objects instead.
        assertFalse(a.equals(b));
    }

    // ----------------------------------------------------------------------
    // toString behaviour
    // ----------------------------------------------------------------------
    @Test
    public void testToStringLiteralWithoutNext() {
        String payload = "abc";
        Node node = new Node(Node.LITERAL, payload);
        String expected = "LITERAL(" + payload + ")";
        assertEquals(expected, node.toString());
    }

    @Test
    public void testToStringLiteralWithNext() {
        Node tail = new Node(Node.LITERAL, "tail");
        Node head = new Node(Node.LITERAL, "head");
        head.setNext(tail);
        String expected = "LITERAL(head)" + head.printNext();
        assertEquals(expected, head.toString());
    }

    @Test
    public void testToStringNonLiteral() {
        Node node = new Node(Node.SIMPLE_KEYWORD, "kw");
        // For non‑literal types, toString falls back to Object.toString()
        String result = node.toString();
        // It should contain the class name and an '@' character.
        assertThat(result, Matchers.startsWith(Node.class.getName() + "@"));
    }

    @Test
    public void testToStringNonLiteralWithNext() {
        Node tail = new Node(Node.LITERAL, "t");
        Node head = new Node(Node.COMPOSITE_KEYWORD, "c");
        head.setNext(tail);
        String result = head.toString();
        // Verify the prefix is Object.toString() style and that the next part is appended.
        assertThat(result, Matchers.startsWith(Node.class.getName() + "@"));
        assertTrue(result.endsWith(head.printNext()));
    }

    // ----------------------------------------------------------------------
    // Edge cases: null value handling in equals and toString
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsWithBothValuesNull() {
        Node a = new Node(Node.LITERAL);
        Node b = new Node(Node.LITERAL);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringLiteralWithNullValue() {
        Node node = new Node(Node.LITERAL, null);
        String expected = "LITERAL(null)";
        assertEquals(expected, node.toString());
    }
}
