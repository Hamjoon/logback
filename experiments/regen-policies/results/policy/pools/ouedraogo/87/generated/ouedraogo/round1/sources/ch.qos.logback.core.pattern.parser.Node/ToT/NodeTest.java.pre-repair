package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    /*** getType ***/
    @Test
    public void testGetTypeReturnsCorrectValue() {
        Node literalNode = new Node(Node.LITERAL);
        Node simpleKeywordNode = new Node(Node.SIMPLE_KEYWORD);
        Node compositeKeywordNode = new Node(Node.COMPOSITE_KEYWORD);

        assertEquals(Node.LITERAL, literalNode.getType());
        assertEquals(Node.SIMPLE_KEYWORD, simpleKeywordNode.getType());
        assertEquals(Node.COMPOSITE_KEYWORD, compositeKeywordNode.getType());
    }

    /*** getValue ***/
    @Test
    public void testGetValueHandlesNullAndNonNull() {
        String val = "someValue";
        Node nodeWithValue = new Node(Node.LITERAL, val);
        Node nodeWithNull = new Node(Node.LITERAL, null);

        assertEquals(val, nodeWithValue.getValue());
        assertNull(nodeWithNull.getValue());
    }

    /*** getNext / setNext ***/
    @Test
    public void testSetAndGetNextLinkage() {
        Node first = new Node(Node.LITERAL, "first");
        Node second = new Node(Node.LITERAL, "second");
        Node third = new Node(Node.LITERAL, "third");

        // initially no next
        assertNull(first.getNext());

        // link nodes
        first.setNext(second);
        second.setNext(third);

        assertSame(second, first.getNext());
        assertSame(third, second.getNext());
        assertNull(third.getNext());
    }

    /*** equals ***/
    @Test
    public void testEqualsVariousScenarios() {
        Node a = new Node(Node.LITERAL, "x");
        Node b = new Node(Node.LITERAL, "x");
        Node c = new Node(Node.LITERAL, "x");
        Node d = new Node(Node.LITERAL, "different");
        Node e = new Node(Node.SIMPLE_KEYWORD, "x");
        Node f = new Node(Node.LITERAL, null);
        Node g = new Node(Node.LITERAL, null);

        // reflexive
        assertTrue(a.equals(a));

        // symmetric & transitive with same content
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertTrue(a.equals(c));
        assertTrue(b.equals(c));

        // different value
        assertFalse(a.equals(d));

        // different type
        assertFalse(a.equals(e));

        // handling of null values
        assertTrue(f.equals(g));
        assertFalse(f.equals(a));

        // chain equality (next pointers)
        a.setNext(d);
        b.setNext(d);
        assertTrue(a.equals(b));

        // different next chain
        b.setNext(e);
        assertFalse(a.equals(b));

        // compare with null and unrelated type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    /*** hashCode ***/
    @Test
    public void testHashCodeConsistencyWithEquals() {
        Node node1 = new Node(Node.LITERAL, "hash");
        Node node2 = new Node(Node.LITERAL, "hash");
        Node node3 = new Node(Node.LITERAL, "different");

        assertEquals(node1.hashCode(), node2.hashCode());
        // Not required to be different, but highly likely
        assertThat(node1.hashCode(), not(equalTo(node3.hashCode())));
    }

    /*** printNext ***/
    @Test
    public void testPrintNextProducesCorrectString() {
        Node head = new Node(Node.LITERAL, "head");
        Node tail = new Node(Node.LITERAL, "tail");

        // no next
        assertEquals("", head.printNext());

        // with next
        head.setNext(tail);
        // The toString of tail will be used; we only check the prefix
        assertThat(head.printNext(), startsWith(" -> "));
        assertThat(head.printNext(), containsString(tail.toString()));
    }

    /*** toString ***/
    @Test
    public void testToStringForLiteralAndNonLiteral() {
        Node literalNode = new Node(Node.LITERAL, "val");
        Node simpleKeywordNode = new Node(Node.SIMPLE_KEYWORD, "ignored");
        Node compositeNode = new Node(Node.COMPOSITE_KEYWORD, null);

        // Literal case should contain LITERAL(value)
        assertThat(literalNode.toString(), containsString("LITERAL(val)"));
        // Non‑literal should fall back to Object.toString()
        assertThat(simpleKeywordNode.toString(), not(containsString("LITERAL")));
        assertThat(compositeNode.toString(), not(containsString("LITERAL")));

        // Verify that the next part is appended correctly
        Node next = new Node(Node.LITERAL, "next");
        literalNode.setNext(next);
        assertThat(literalNode.toString(), containsString(" -> "));
        assertThat(literalNode.toString(), endsWith(next.toString()));
    }

    /*** edge case: deep equality chain ***/
    @Test
    public void testDeepEqualityAcrossMultipleLinks() {
        // Build two identical chains of three nodes each
        Node a1 = new Node(Node.LITERAL, "a");
        Node b1 = new Node(Node.LITERAL, "b");
        Node c1 = new Node(Node.LITERAL, "c");
        a1.setNext(b1);
        b1.setNext(c1);

        Node a2 = new Node(Node.LITERAL, "a");
        Node b2 = new Node(Node.LITERAL, "b");
        Node c2 = new Node(Node.LITERAL, "c");
        a2.setNext(b2);
        b2.setNext(c2);

        assertTrue(a1.equals(a2));
        assertTrue(b1.equals(b2));
        assertTrue(c1.equals(c2));

        // Modify one node deep in the chain
        c2 = new Node(Node.LITERAL, "different");
        b2.setNext(c2);
        assertFalse(a1.equals(a2));
    }

    /*** error scenario: self‑reference loop ***/
    @Test
    public void testEqualsHandlesSelfReferenceLoopGracefully() {
        Node node = new Node(Node.LITERAL, "loop");
        node.setNext(node); // create a cycle

        // equals should not cause StackOverflow; it will compare next recursively
        // Since both sides are the same instance, it returns true early.
        assertTrue(node.equals(node));

        // Compare with another node having the same loop structure
        Node other = new Node(Node.LITERAL, "loop");
        other.setNext(other);
        assertTrue(node.equals(other));
    }
}
