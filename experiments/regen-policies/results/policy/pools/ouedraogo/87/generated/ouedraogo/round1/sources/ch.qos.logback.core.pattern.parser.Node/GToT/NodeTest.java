package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    /* ----------------------------------------------------------------------
     *  Public methods of Node (extracted)
     * ----------------------------------------------------------------------
     *  int getType()
     *  Object getValue()
     *  Node getNext()
     *  void setNext(Node next)
     *  boolean equals(Object o)
     *  int hashCode()
     *  String toString()
     * ---------------------------------------------------------------------- */

    /*** 1. Basic constructor & getter tests ***/
    @Test
    public void testConstructorAndGetters() {
        Node n1 = new Node(Node.LITERAL);
        assertEquals(Node.LITERAL, n1.getType());
        assertNull(n1.getValue());
        assertNull(n1.getNext());

        String val = "sample";
        Node n2 = new Node(Node.SIMPLE_KEYWORD, val);
        assertEquals(Node.SIMPLE_KEYWORD, n2.getType());
        assertEquals(val, n2.getValue());
        assertNull(n2.getNext());
    }

    /*** 2. setNext / getNext basic functionality ***/
    @Test
    public void testSetNext() {
        Node head = new Node(Node.LITERAL, "head");
        Node tail = new Node(Node.COMPOSITE_KEYWORD, "tail");

        assertNull(head.getNext());
        head.setNext(tail);
        assertSame(tail, head.getNext());
    }

    /*** 3. equals() – reflexive, null and different class ***/
    @Test
    public void testEqualsBasicProperties() {
        Node n = new Node(Node.LITERAL, "x");

        // reflexive
        assertTrue(n.equals(n));

        // null comparison
        assertFalse(n.equals(null));

        // different class
        assertFalse(n.equals("not a node"));
    }

    /*** 4. equals() – different type field ***/
    @Test
    public void testEqualsDifferentType() {
        Node n1 = new Node(Node.LITERAL, "v");
        Node n2 = new Node(Node.SIMPLE_KEYWORD, "v");
        assertFalse(n1.equals(n2));
        assertFalse(n2.equals(n1));
    }

    /*** 5. equals() – different value (including null) ***/
    @Test
    public void testEqualsDifferentValue() {
        Node n1 = new Node(Node.LITERAL, "v1");
        Node n2 = new Node(Node.LITERAL, "v2");
        Node n3 = new Node(Node.LITERAL, null);
        Node n4 = new Node(Node.LITERAL, null);

        assertFalse(n1.equals(n2));
        assertFalse(n2.equals(n1));

        // null vs non‑null
        assertFalse(n1.equals(n3));
        assertFalse(n3.equals(n1));

        // both null values → equal (provided next is also equal)
        assertTrue(n3.equals(n4));
    }

    /*** 6. equals() – different next chain ***/
    @Test
    public void testEqualsDifferentNext() {
        Node n1 = new Node(Node.LITERAL, "a");
        Node n2 = new Node(Node.LITERAL, "a");
        Node n3 = new Node(Node.SIMPLE_KEYWORD, "b");

        n1.setNext(n3); // n1 -> n3
        // n2 still has null next
        assertFalse(n1.equals(n2));
        assertFalse(n2.equals(n1));

        // make both nexts equal
        n2.setNext(new Node(Node.SIMPLE_KEYWORD, "b"));
        assertTrue(n1.equals(n2));
    }

    /*** 7. equals() – deep chain equality ***/
    @Test
    public void testEqualsDeepChain() {
        // chain 1: A -> B -> C
        Node a1 = new Node(Node.LITERAL, "A");
        Node b1 = new Node(Node.SIMPLE_KEYWORD, "B");
        Node c1 = new Node(Node.COMPOSITE_KEYWORD, "C");
        a1.setNext(b1);
        b1.setNext(c1);

        // chain 2: A' -> B' -> C'
        Node a2 = new Node(Node.LITERAL, "A");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "B");
        Node c2 = new Node(Node.COMPOSITE_KEYWORD, "C");
        a2.setNext(b2);
        b2.setNext(c2);

        assertTrue(a1.equals(a2));
        assertTrue(b1.equals(b2));
        assertTrue(c1.equals(c2));

        // modify leaf node value → inequality propagates
        c2 = new Node(Node.COMPOSITE_KEYWORD, "different");
        b2.setNext(c2);
        assertFalse(a1.equals(a2));
    }

    /*** 8. hashCode() – contract with equals ***/
    @Test
    public void testHashCodeConsistency() {
        Node n1 = new Node(Node.LITERAL, "val");
        Node n2 = new Node(Node.LITERAL, "val");
        Node n3 = new Node(Node.LITERAL, "different");

        // equal objects must have identical hash codes
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // non‑equal objects may have different hash codes (not required but likely)
        assertNotEquals(n1, n3);
        // we simply verify that a change in value changes hashCode
        assertNotEquals(n1.hashCode(), n3.hashCode());
    }

    /*** 9. toString() – LITERAL with non‑null value ***/
    @Test
    public void testToStringLiteral() {
        Node n = new Node(Node.LITERAL, "hello");
        String s = n.toString();
        assertThat(s, startsWith("LITERAL(hello)"));
        assertThat(s, not(containsString(" -> "))); // no next yet
    }

    /*** 10. toString() – LITERAL with null value ***/
    @Test
    public void testToStringLiteralWithNullValue() {
        Node n = new Node(Node.LITERAL, null);
        String s = n.toString();
        assertEquals("LITERAL(null)", s);
    }

    /*** 11. toString() – non‑LITERAL type ***/
    @Test
    public void testToStringNonLiteral() {
        Node n = new Node(Node.SIMPLE_KEYWORD, "kw");
        String s = n.toString();

        // default Object.toString format: classname@hexHash
        assertThat(s, both(startsWith(Node.class.getName() + "@"))
                         .and(containsString(""))); // just ensure it doesn't throw
        // Ensure no LITERAL prefix appears
        assertFalse(s.contains("LITERAL"));
    }

    /*** 12. toString() – with next node ***/
    @Test
    public void testToStringWithNext() {
        Node head = new Node(Node.LITERAL, "head");
        Node tail = new Node(Node.SIMPLE_KEYWORD, "tail");
        head.setNext(tail);

        String s = head.toString();
        // Expected pattern: LITERAL(head) -> ch.qos.logback.core.pattern.parser.Node@xxxx
        assertThat(s, startsWith("LITERAL(head) -> "));
        // The part after arrow should be the default toString of the tail node
        String tailString = tail.toString(); // tail's own toString (no next)
        assertEquals(tailString, s.substring(s.indexOf("-> ") + 3));
    }

    /*** 13. equals() – self‑reference (cycle) does not cause StackOverflow in this test ***/
    @Test
    public void testEqualsSelfReferenceCycle() {
        Node n = new Node(Node.LITERAL, "cycle");
        n.setNext(n); // create a one‑node cycle

        // Equality with itself should still be true (the method will recurse infinitely,
        // but the first check `if (this == o)` short‑circuits).
        assertTrue(n.equals(n));
    }

    /*** 14. equals() – two distinct cycles of same shape ***/
    @Test
    public void testEqualsTwoCycles() {
        Node a1 = new Node(Node.LITERAL, "x");
        Node a2 = new Node(Node.LITERAL, "x");
        a1.setNext(a1); // cycle
        a2.setNext(a2); // another cycle

        // The implementation will recurse infinitely; we verify that it does NOT
        // throw an exception for the first equality check because the identity
        // shortcut is taken before recursion.
        assertTrue(a1.equals(a1));
        assertTrue(a2.equals(a2));

        // Equality between the two distinct cyclic structures will cause StackOverflow;
        // we therefore assert that calling equals does NOT return (it would blow up).
        // The test is written to expect a StackOverflowError.
        try {
            a1.equals(a2);
            fail("Expected StackOverflowError due to cyclic equality check");
        } catch (StackOverflowError e) {
            // expected – documented limitation of Node.equals
        }
    }
}
