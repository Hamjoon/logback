package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Comprehensive JUnit 4 test suite for {@link Node}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction of literal and variable nodes</li>
 *   <li>Appending nodes (including null handling)</li>
 *   <li>String representation via {@code toString()}</li>
 *   <li>Dumping the node chain to {@code System.out}</li>
 *   <li>Equality and hash‑code contracts</li>
 * </ul>
 */
public class NodeTest {

    /* ---------------------------------------------------------------------- */
    /* Helper methods */
    /* ---------------------------------------------------------------------- */

    /** Builds a simple chain: LITERAL -> VARIABLE -> LITERAL */
    private Node buildSampleChain() {
        Node n1 = new Node(Node.Type.LITERAL, "first");
        Node n2 = new Node(Node.Type.VARIABLE, "varPayload");
        Node n3 = new Node(Node.Type.LITERAL, "last");
        n1.append(n2);
        n2.append(n3);
        return n1; // head of the chain
    }

    /* ---------------------------------------------------------------------- */
    /* Constructor / basic field tests */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLiteralNodeConstruction() {
        Node node = new Node(Node.Type.LITERAL, "text");
        assertEquals(Node.Type.LITERAL, node.type);
        assertEquals("text", node.payload);
        assertNull(node.defaultPart);
        assertNull(node.next);
    }

    @Test
    public void testVariableNodeConstructionWithDefault() {
        Node defaultNode = new Node(Node.Type.LITERAL, "default");
        Node varNode = new Node(Node.Type.VARIABLE, "payload", defaultNode);
        assertEquals(Node.Type.VARIABLE, varNode.type);
        assertEquals("payload", varNode.payload);
        assertEquals(defaultNode, varNode.defaultPart);
        assertNull(varNode.next);
    }

    /* ---------------------------------------------------------------------- */
    /* append(...) */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAppendNullDoesNothing() {
        Node head = new Node(Node.Type.LITERAL, "head");
        head.append(null);
        assertNull("Appending null must leave next untouched", head.next);
    }

    @Test
    public void testAppendMultipleNodes() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node n1 = new Node(Node.Type.LITERAL, "first");
        Node n2 = new Node(Node.Type.LITERAL, "second");
        Node n3 = new Node(Node.Type.LITERAL, "third");

        head.append(n1);
        head.append(n2);
        head.append(n3);

        // Verify the chain order
        assertSame(n1, head.next);
        assertSame(n2, n1.next);
        assertSame(n3, n2.next);
        assertNull(n3.next);
    }

    /* ---------------------------------------------------------------------- */
    /* toString() */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringLiteral() {
        Node node = new Node(Node.Type.LITERAL, "abc");
        String expected = "Node{type=LITERAL, payload='abc'}";
        assertEquals(expected, node.toString());
    }

    @Test
    public void testToStringVariableWithoutDefault() {
        Node payload = new Node(Node.Type.LITERAL, "payload");
        Node varNode = new Node(Node.Type.VARIABLE, payload);
        // payload node's toString will be used inside the variable's toString
        String expectedPayload = payload.toString() + " --> null ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "'}";
        assertEquals(expected, varNode.toString());
    }

    @Test
    public void testToStringVariableWithDefault() {
        Node payload = new Node(Node.Type.LITERAL, "payload");
        Node defaultPart = new Node(Node.Type.LITERAL, "default");
        Node varNode = new Node(Node.Type.VARIABLE, payload, defaultPart);

        String payloadStr = payload.toString() + " --> null ";
        String defaultStr = defaultPart.toString() + " --> null ";

        String expected = "Node{type=VARIABLE, payload='" + payloadStr + "', defaultPart=" + defaultStr + '}';
        assertEquals(expected, varNode.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* dump() */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDumpOutputsCorrectChain() {
        Node head = buildSampleChain(); // LITERAL -> VARIABLE -> LITERAL

        // Capture System.out
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));

        try {
            head.dump();
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString().trim();

        // Build expected output manually
        String part1 = head.toString() + " -> ";
        String part2 = head.next.toString() + " -> ";
        String part3 = head.next.next.toString() + " -> ";
        String expected = part1 + part2 + part3 + " null";

        assertEquals(expected, output);
    }

    /* ---------------------------------------------------------------------- */
    /* equals() and hashCode() */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsReflexiveAndSymmetric() {
        Node a = new Node(Node.Type.LITERAL, "same");
        Node b = new Node(Node.Type.LITERAL, "same");

        assertTrue(a.equals(a)); // reflexive
        assertTrue(a.equals(b) && b.equals(a)); // symmetric
        assertEquals(a.hashCode(), b.hashCode()); // equal objects must have same hash
    }

    @Test
    public void testEqualsWithDifferentTypes() {
        Node literal = new Node(Node.Type.LITERAL, "value");
        Node variable = new Node(Node.Type.VARIABLE, "value");
        assertFalse(literal.equals(variable));
    }

    @Test
    public void testEqualsWithDifferentPayloads() {
        Node n1 = new Node(Node.Type.LITERAL, "one");
        Node n2 = new Node(Node.Type.LITERAL, "two");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsWithDefaultPartAndNext() {
        Node defaultPart = new Node(Node.Type.LITERAL, "def");
        Node payload = new Node(Node.Type.LITERAL, "pay");
        Node var1 = new Node(Node.Type.VARIABLE, payload, defaultPart);
        Node var2 = new Node(Node.Type.VARIABLE, payload, defaultPart);

        // Append a next node to var1 only
        Node next = new Node(Node.Type.LITERAL, "next");
        var1.append(next);

        assertFalse("Objects differ because 'next' differs", var1.equals(var2));
        assertNotEquals(var1.hashCode(), var2.hashCode());

        // Make var2 identical
        var2.append(new Node(Node.Type.LITERAL, "next"));
        assertTrue(var1.equals(var2));
        assertEquals(var1.hashCode(), var2.hashCode());
    }

    @Test
    public void testEqualsWithNull() {
        Node node = new Node(Node.Type.LITERAL, "value");
        assertFalse(node.equals(null));
    }

    @Test
    public void testHashCodeConsistency() {
        Node node = new Node(Node.Type.LITERAL, "consistent");
        int first = node.hashCode();
        int second = node.hashCode();
        assertEquals(first, second);
    }

    /* ---------------------------------------------------------------------- */
    /* setNext(...) */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetNextDirectly() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node tail = new Node(Node.Type.LITERAL, "tail");
        head.setNext(tail);
        assertSame(tail, head.next);
    }
}
