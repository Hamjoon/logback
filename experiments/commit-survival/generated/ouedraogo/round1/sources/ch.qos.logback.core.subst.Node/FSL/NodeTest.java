package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link Node}.
 */
public class NodeTest {

    /* --------------------------------------------------------------------- */
    /*  toString() tests                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void literalNodeToString() {
        Node n = new Node(Node.Type.LITERAL, "abc");
        assertEquals("Node{type=LITERAL, payload='abc'}", n.toString());
    }

    @Test
    public void variableNodeToStringWithoutDefault() {
        // payload is a simple literal node
        Node payload = new Node(Node.Type.LITERAL, "x");
        Node var = new Node(Node.Type.VARIABLE, payload);
        String expectedPayloadPart = "Node{type=LITERAL, payload='x'} --> null ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayloadPart + "'}";
        assertEquals(expected, var.toString());
    }

    @Test
    public void variableNodeToStringWithDefault() {
        Node payload = new Node(Node.Type.LITERAL, "x");
        Node defaultPart = new Node(Node.Type.LITERAL, "def");
        Node var = new Node(Node.Type.VARIABLE, payload, defaultPart);

        String expectedPayload = "Node{type=LITERAL, payload='x'} --> null ";
        String expectedDefault = "Node{type=LITERAL, payload='def'} --> null ";

        String actual = var.toString();

        // Verify the overall structure – use containsString to avoid fragile white‑space issues
        assertThat(actual, allOf(
                startsWith("Node{type=VARIABLE, payload='"),
                containsString(expectedPayload),
                containsString(", defaultPart=" + expectedDefault),
                endsWith("}")));
    }

    /* --------------------------------------------------------------------- */
    /*  append() tests                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void appendSingleNode() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node tail = new Node(Node.Type.LITERAL, "tail");
        head.append(tail);
        assertSame(tail, head.next);
    }

    @Test
    public void appendNullDoesNothing() {
        Node head = new Node(Node.Type.LITERAL, "head");
        head.append(null);
        assertNull(head.next);
    }

    @Test
    public void appendMultipleNodesCreatesChain() {
        Node n1 = new Node(Node.Type.LITERAL, "1");
        Node n2 = new Node(Node.Type.LITERAL, "2");
        Node n3 = new Node(Node.Type.LITERAL, "3");

        n1.append(n2);
        n1.append(n3); // should be appended after n2

        assertSame(n2, n1.next);
        assertSame(n3, n2.next);
        assertNull(n3.next);
    }

    /* --------------------------------------------------------------------- */
    /*  setNext() test                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void setNextReplacesExistingLink() {
        Node first = new Node(Node.Type.LITERAL, "first");
        Node second = new Node(Node.Type.LITERAL, "second");
        Node third = new Node(Node.Type.LITERAL, "third");

        first.setNext(second);
        assertSame(second, first.next);

        // replace with third
        first.setNext(third);
        assertSame(third, first.next);
        assertNull(third.next);
    }

    /* --------------------------------------------------------------------- */
    /*  equals() / hashCode() tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void equalsAndHashCodeIdenticalNodes() {
        Node payload = new Node(Node.Type.LITERAL, "p");
        Node defaultPart = new Node(Node.Type.LITERAL, "d");
        Node n1 = new Node(Node.Type.VARIABLE, payload, defaultPart);
        Node n2 = new Node(Node.Type.VARIABLE, payload, defaultPart);

        // both have identical structure and no next node
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // add a next node to both
        Node next = new Node(Node.Type.LITERAL, "next");
        n1.setNext(next);
        n2.setNext(new Node(Node.Type.LITERAL, "next"));
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void equalsDetectsDifferences() {
        Node a = new Node(Node.Type.LITERAL, "a");
        Node b = new Node(Node.Type.LITERAL, "b");
        Node a2 = new Node(Node.Type.LITERAL, "a");

        // different payload
        assertNotEquals(a, b);

        // same payload but different type
        Node var = new Node(Node.Type.VARIABLE, a);
        assertNotEquals(a, var);

        // different defaultPart
        Node var1 = new Node(Node.Type.VARIABLE, a, b);
        Node var2 = new Node(Node.Type.VARIABLE, a, a2);
        assertNotEquals(var1, var2);

        // different next chain
        Node head1 = new Node(Node.Type.LITERAL, "h");
        Node head2 = new Node(Node.Type.LITERAL, "h");
        head1.append(new Node(Node.Type.LITERAL, "next1"));
        head2.append(new Node(Node.Type.LITERAL, "next2"));
        assertNotEquals(head1, head2);
    }

    /* --------------------------------------------------------------------- */
    /*  recursive() test (package‑private)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void recursiveBuildsExpectedString() {
        Node n1 = new Node(Node.Type.LITERAL, "1");
        Node n2 = new Node(Node.Type.LITERAL, "2");
        Node n3 = new Node(Node.Type.LITERAL, "3");
        n1.append(n2);
        n2.append(n3);

        StringBuilder sb = new StringBuilder();
        n1.recursive(n1, sb);

        // Expected pattern: each node's toString() followed by " --> " and finally "null "
        String expected = ""
                + "Node{type=LITERAL, payload='1'} --> "
                + "Node{type=LITERAL, payload='2'} --> "
                + "Node{type=LITERAL, payload='3'} --> "
                + "null ";

        assertEquals(expected, sb.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  dump() test – captures System.out                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void dumpProducesCorrectSequence() {
        // Build a tiny chain: head -> tail
        Node head = new Node(Node.Type.LITERAL, "head");
        Node tail = new Node(Node.Type.LITERAL, "tail");
        head.append(tail);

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

        // Expected format: "<head.toString()> -> <tail.toString()> ->  null"
        String expected = head.toString() + " -> " + tail.toString() + " ->  null";
        assertEquals(expected, output);
    }
}
