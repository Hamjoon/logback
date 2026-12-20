package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link Node}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors and methods.</li>
 *   <li>Typical usage scenarios.</li>
 *   <li>Edge‑case handling (null payload, null defaultPart, null argument to {@code append}, etc.).</li>
 *   <li>Correct {@code equals} / {@code hashCode} contract.</li>
 *   <li>String representation via {@code toString} for both {@code LITERAL} and {@code VARIABLE} nodes.</li>
 *   <li>Output of {@code dump()} (captured from {@code System.out}).</li>
 * </ul>
 */
public class NodeTest {

    /** Helper to capture System.out output produced by {@code dump()}. */
    private String captureDump(Node node) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(baos));
            node.dump();
        } finally {
            System.setOut(originalOut);
        }
        return baos.toString();
    }

    // ----------------------------------------------------------------------
    // 1. Constructors & basic toString()
    // ----------------------------------------------------------------------
    @Test
    public void testLiteralNodeToString() {
        Node literal = new Node(Node.Type.LITERAL, "hello");
        String expected = "Node{type=LITERAL, payload='hello'}";
        assertEquals(expected, literal.toString());
    }

    @Test
    public void testLiteralNodeToStringWithNullPayload() {
        Node literal = new Node(Node.Type.LITERAL, null);
        String expected = "Node{type=LITERAL, payload='null'}";
        assertEquals(expected, literal.toString());
    }

    @Test
    public void testVariableNodeToStringWithoutDefault() {
        Node varPayload = new Node(Node.Type.LITERAL, "payload");
        Node variable = new Node(Node.Type.VARIABLE, varPayload);
        // Expected format: Node{type=VARIABLE, payload='Node{type=LITERAL, payload='payload'} --> null '}
        StringBuilder sb = new StringBuilder();
        sb.append("Node{type=VARIABLE, payload='");
        sb.append(varPayload.toString()).append(" --> null ");
        sb.append("'}");
        assertEquals(sb.toString(), variable.toString());
    }

    @Test
    public void testVariableNodeToStringWithDefault() {
        Node defaultNode = new Node(Node.Type.LITERAL, "def");
        Node varPayload = new Node(Node.Type.LITERAL, "payload");
        Node variable = new Node(Node.Type.VARIABLE, varPayload, defaultNode);

        // Build expected string manually
        StringBuilder expected = new StringBuilder();
        expected.append("Node{type=VARIABLE, payload='");
        expected.append(varPayload.toString()).append(" --> null ");
        expected.append("', defaultPart=");
        expected.append(defaultNode.toString()).append(" --> null ");
        expected.append('}');
        assertEquals(expected.toString(), variable.toString());
    }

    // ----------------------------------------------------------------------
    // 2. append(Node) – package‑private, exercised from same package
    // ----------------------------------------------------------------------
    @Test
    public void testAppendAddsNodeAtEnd() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node middle = new Node(Node.Type.LITERAL, "middle");
        Node tail = new Node(Node.Type.LITERAL, "tail");

        head.append(middle);
        head.append(tail);

        // Verify chain: head -> middle -> tail -> null
        assertSame(middle, head.next);
        assertSame(tail, middle.next);
        assertNull(tail.next);
    }

    @Test
    public void testAppendNullDoesNothing() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node before = head; // keep reference
        head.append(null);
        assertSame(before, head); // still the same instance
        assertNull(head.next);
    }

    // ----------------------------------------------------------------------
    // 3. setNext(Node) and dump()
    // ----------------------------------------------------------------------
    @Test
    public void testSetNextCreatesChainAndDumpOutputsCorrectly() {
        Node first = new Node(Node.Type.LITERAL, "first");
        Node second = new Node(Node.Type.LITERAL, "second");
        Node third = new Node(Node.Type.LITERAL, "third");

        first.setNext(second);
        second.setNext(third);

        String dumpOutput = captureDump(first);
        // Expected pattern:
        // Node{type=LITERAL, payload='first'} -> Node{type=LITERAL, payload='second'} -> Node{type=LITERAL, payload='third'} ->  null
        String expected = "Node{type=LITERAL, payload='first'} -> Node{type=LITERAL, payload='second'} -> Node{type=LITERAL, payload='third'} ->  null";
        // The dump method prints spaces before "null", matching the implementation.
        assertEquals(expected, dumpOutput.trim());
    }

    // ----------------------------------------------------------------------
    // 4. equals() and hashCode()
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        Node node = new Node(Node.Type.LITERAL, "x");
        assertTrue(node.equals(node));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        Node a = new Node(Node.Type.LITERAL, "a");
        Node b = new Node(Node.Type.LITERAL, "a");
        Node c = new Node(Node.Type.LITERAL, "a");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        assertTrue(a.equals(c));
        assertTrue(b.equals(c));
        assertTrue(c.equals(a));
    }

    @Test
    public void testEqualsWithDifferentType() {
        Node literal = new Node(Node.Type.LITERAL, "x");
        Node variable = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "x"));
        assertFalse(literal.equals(variable));
    }

    @Test
    public void testEqualsWithNullPayloadAndDefaultPart() {
        Node n1 = new Node(Node.Type.VARIABLE, null, null);
        Node n2 = new Node(Node.Type.VARIABLE, null, null);
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentPayload() {
        Node n1 = new Node(Node.Type.LITERAL, "a");
        Node n2 = new Node(Node.Type.LITERAL, "b");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsWithDifferentDefaultPart() {
        Node default1 = new Node(Node.Type.LITERAL, "def1");
        Node default2 = new Node(Node.Type.LITERAL, "def2");
        Node v1 = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "p"), default1);
        Node v2 = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "p"), default2);
        assertFalse(v1.equals(v2));
    }

    @Test
    public void testEqualsConsidersNextChain() {
        Node head1 = new Node(Node.Type.LITERAL, "head");
        Node tail1 = new Node(Node.Type.LITERAL, "tail");
        head1.setNext(tail1);

        Node head2 = new Node(Node.Type.LITERAL, "head");
        Node tail2 = new Node(Node.Type.LITERAL, "tail");
        head2.setNext(tail2);

        assertTrue(head1.equals(head2));
        assertEquals(head1.hashCode(), head2.hashCode());

        // Change tail of second chain
        Node differentTail = new Node(Node.Type.LITERAL, "different");
        head2.setNext(differentTail);
        assertFalse(head1.equals(head2));
    }

    @Test
    public void testEqualsAgainstNullAndOtherClass() {
        Node node = new Node(Node.Type.LITERAL, "x");
        assertFalse(node.equals(null));
        assertFalse(node.equals("some string"));
    }

    // ----------------------------------------------------------------------
    // 5. hashCode consistency with equals
    // ----------------------------------------------------------------------
    @Test
    public void testHashCodeConsistency() {
        Node n1 = new Node(Node.Type.LITERAL, "value");
        Node n2 = new Node(Node.Type.LITERAL, "value");
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // Modify n2 slightly
        n2.setNext(new Node(Node.Type.LITERAL, "next"));
        assertNotEquals(n1, n2);
        // Hash codes may differ; they are *allowed* to differ when objects differ.
    }
}
