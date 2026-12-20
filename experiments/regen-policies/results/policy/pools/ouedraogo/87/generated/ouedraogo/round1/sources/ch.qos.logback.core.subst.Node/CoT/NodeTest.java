package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * JUnit‑4 test suite for {@link Node}.
 *
 * The tests are grouped according to the public API of {@link Node}:
 * <ul>
 *   <li>Constructors and {@code toString}</li>
 *   <li>Appending nodes (package‑private but exercised via the public API)</li>
 *   <li>{@code dump}</li>
 *   <li>{@code equals} and {@code hashCode}</li>
 * </ul>
 */
public class NodeTest {

    /* -------------------------------------------------
     *  Public API extraction (for documentation)
     * -------------------------------------------------
     *
     * public Node(Node.Type type, Object payload)
     * public Node(Node.Type type, Object payload, Object defaultPart)
     * public String toString()
     * public void dump()
     * public void setNext(Node n)
     * public boolean equals(Object o)
     * public int hashCode()
     *
     * ------------------------------------------------- */

    /** Helper to create a simple literal node. */
    private Node literal(String text) {
        return new Node(Node.Type.LITERAL, text);
    }

    /** Helper to create a variable node with optional default part. */
    private Node variable(Node payload, Node defaultPart) {
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    /** Helper to capture System.out output produced by {@link Node#dump()}. */
    private String captureDump(Node node) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(baos)) {
            System.setOut(ps);
            node.dump();
        } finally {
            System.setOut(originalOut);
        }
        return baos.toString().trim();
    }

    /* -------------------------------------------------
     *  toString() tests
     * ------------------------------------------------- */

    @Test
    public void testLiteralNodeToString() {
        Node n = literal("hello");
        String expected = "Node{type=LITERAL, payload='hello'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void testVariableNodeToStringWithoutDefault() {
        // payload chain: p1 -> p2
        Node p1 = literal("first");
        Node p2 = literal("second");
        p1.setNext(p2);

        Node var = variable(p1, null);
        String s = var.toString();

        // The string must contain the VARIABLE type and the payload chain representation
        assertTrue(s.startsWith("Node{type=VARIABLE, payload='"));
        assertTrue(s.contains("Node{type=LITERAL, payload='first'} --> "));
        assertTrue(s.contains("Node{type=LITERAL, payload='second'} --> null "));
        assertTrue(s.endsWith("'}"));
        // No defaultPart part should be present
        assertFalse(s.contains("defaultPart"));
    }

    @Test
    public void testVariableNodeToStringWithDefault() {
        // payload chain
        Node p = literal("payload");
        // default part chain
        Node d1 = literal("def1");
        Node d2 = literal("def2");
        d1.setNext(d2);

        Node var = variable(p, d1);
        String s = var.toString();

        // Verify payload part
        assertTrue(s.contains("Node{type=LITERAL, payload='payload'} --> null "));
        // Verify default part part
        assertTrue(s.contains(", defaultPart=Node{type=LITERAL, payload='def1'} --> Node{type=LITERAL, payload='def2'} --> null "));
    }

    @Test
    public void testToStringWithNullTypeReturnsNull() {
        Node n = new Node(null, "any");
        assertNull("toString should return null when type is null", n.toString());
    }

    /* -------------------------------------------------
     *  append() edge cases (package‑private, exercised via public API)
     * ------------------------------------------------- */

    @Test
    public void testAppendNullNodeDoesNotChangeNext() {
        Node head = literal("head");
        Node originalNext = head.next; // should be null
        head.append(null); // method is package‑private but we can still call it because test is in same package
        assertSame("Appending null must not alter the next reference", originalNext, head.next);
    }

    @Test
    public void testAppendMultipleNodesBuildsChain() {
        Node head = literal("head");
        Node n1 = literal("n1");
        Node n2 = literal("n2");
        Node n3 = literal("n3");

        head.append(n1);
        head.append(n2);
        head.append(n3);

        // Verify the chain
        assertSame(n1, head.next);
        assertSame(n2, n1.next);
        assertSame(n3, n2.next);
        assertNull(n3.next);
    }

    /* -------------------------------------------------
     *  dump() output verification
     * ------------------------------------------------- */

    @Test
    public void testDumpProducesCorrectRepresentation() {
        // Build a small chain: head -> mid -> tail
        Node head = literal("head");
        Node mid = literal("mid");
        Node tail = literal("tail");
        head.setNext(mid);
        mid.setNext(tail);

        String output = captureDump(head);
        // Expected pattern: Node{type=LITERAL, payload='head'} -> Node{type=LITERAL, payload='mid'} -> Node{type=LITERAL, payload='tail'} ->  null
        assertTrue(output.contains("Node{type=LITERAL, payload='head'}"));
        assertTrue(output.contains("Node{type=LITERAL, payload='mid'}"));
        assertTrue(output.contains("Node{type=LITERAL, payload='tail'}"));
        assertTrue(output.endsWith("null"));
    }

    /* -------------------------------------------------
     *  equals() and hashCode() tests
     * ------------------------------------------------- */

    @Test
    public void testEqualsSelf() {
        Node n = literal("self");
        assertTrue(n.equals(n));
    }

    @Test
    public void testEqualsNull() {
        Node n = literal("x");
        assertFalse(n.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Node n = literal("x");
        assertFalse(n.equals("not a node"));
    }

    @Test
    public void testEqualsDifferentType() {
        Node n1 = new Node(Node.Type.LITERAL, "value");
        Node n2 = new Node(Node.Type.VARIABLE, "value");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentPayload() {
        Node n1 = literal("a");
        Node n2 = literal("b");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentDefaultPart() {
        Node payload = literal("payload");
        Node default1 = literal("def1");
        Node default2 = literal("def2");
        Node n1 = variable(payload, default1);
        Node n2 = variable(payload, default2);
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentNext() {
        Node n1 = literal("head");
        Node n2 = literal("head");
        n1.setNext(literal("next"));
        // n2 has no next
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsDeepStructure() {
        // Build identical deep structures and verify equality
        Node p1 = literal("p1");
        Node p2 = literal("p2");
        p1.setNext(p2);
        Node d1 = literal("d1");
        Node var1 = variable(p1, d1);

        Node p1Copy = literal("p1");
        Node p2Copy = literal("p2");
        p1Copy.setNext(p2Copy);
        Node d1Copy = literal("d1");
        Node var2 = variable(p1Copy, d1Copy);

        assertTrue(var1.equals(var2));
        assertEquals(var1.hashCode(), var2.hashCode());
    }

    @Test
    public void testHashCodeConsistency() {
        Node n = literal("consistent");
        int first = n.hashCode();
        int second = n.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testHashCodeChangesWhenStateChanges() {
        Node n = literal("initial");
        int hash1 = n.hashCode();

        // Change next reference – this should affect hashCode
        n.setNext(literal("next"));
        int hash2 = n.hashCode();

        assertNotEquals("Hash code must reflect state change", hash1, hash2);
    }
}
