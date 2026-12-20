package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.Node.Type;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class NodeTest {

    /** Helper to create a simple literal node. */
    private Node literal(String text) {
        return new Node(Type.LITERAL, text);
    }

    /** Helper to create a variable node with a payload chain. */
    private Node variable(Node payload, Node defaultPart) {
        if (defaultPart == null) {
            return new Node(Type.VARIABLE, payload);
        }
        return new Node(Type.VARIABLE, payload, defaultPart);
    }

    @Test
    public void literalNode_toString_isFormattedCorrectly() {
        Node n = new Node(Type.LITERAL, "hello");
        assertEquals("Node{type=LITERAL, payload='hello'}", n.toString());
    }

    @Test
    public void variableNode_toString_withoutDefault_isFormattedCorrectly() {
        // Build payload chain: p1 -> p2
        Node p1 = literal("p1");
        Node p2 = literal("p2");
        p1.append(p2); // p1.next = p2

        Node var = new Node(Type.VARIABLE, p1);
        String expectedPayload = "Node{type=LITERAL, payload='p1'} --> Node{type=LITERAL, payload='p2'} --> null ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "'}";
        assertEquals(expected, var.toString());
    }

    @Test
    public void variableNode_toString_withDefault_isFormattedCorrectly() {
        // Payload chain: a
        Node payload = literal("payload");
        // Default part chain: d1 -> d2
        Node d1 = literal("d1");
        Node d2 = literal("d2");
        d1.append(d2);

        Node var = new Node(Type.VARIABLE, payload, d1);
        String expectedPayload = "Node{type=LITERAL, payload='payload'} --> null ";
        String expectedDefault = "Node{type=LITERAL, payload='d1'} --> Node{type=LITERAL, payload='d2'} --> null ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "', defaultPart=" + expectedDefault + '}';
        assertEquals(expected, var.toString());
    }

    @Test
    public void append_addsNodeAtEnd_ofChain() {
        Node head = literal("head");
        Node n1 = literal("n1");
        Node n2 = literal("n2");

        head.append(n1);
        head.append(n2);

        assertSame(n1, head.next);
        assertSame(n2, head.next.next);
        assertNull(head.next.next.next);
    }

    @Test
    public void append_nullDoesNothing() {
        Node head = literal("head");
        head.append(null);
        assertNull(head.next);
    }

    @Test
    public void setNext_directlyAssignsNextReference() {
        Node a = literal("a");
        Node b = literal("b");
        a.setNext(b);
        assertSame(b, a.next);
    }

    @Test
    public void equals_reflexiveAndSymmetric() {
        Node a1 = new Node(Type.LITERAL, "x");
        Node a2 = new Node(Type.LITERAL, "x");

        // reflexive
        assertTrue(a1.equals(a1));

        // symmetric
        assertTrue(a1.equals(a2));
        assertTrue(a2.equals(a1));

        // transitive
        Node a3 = new Node(Type.LITERAL, "x");
        assertTrue(a1.equals(a2));
        assertTrue(a2.equals(a3));
        assertTrue(a1.equals(a3));
    }

    @Test
    public void equals_handlesDifferentFields() {
        Node base = new Node(Type.LITERAL, "base");
        // different type
        Node diffType = new Node(Type.VARIABLE, "base");
        // different payload
        Node diffPayload = new Node(Type.LITERAL, "other");
        // different defaultPart
        Node withDefault = new Node(Type.LITERAL, "base", literal("def"));
        // different next
        Node withNext = new Node(Type.LITERAL, "base");
        withNext.setNext(literal("next"));

        assertFalse(base.equals(null));
        assertFalse(base.equals("not a node"));
        assertFalse(base.equals(diffType));
        assertFalse(base.equals(diffPayload));
        assertFalse(base.equals(withDefault));
        assertFalse(base.equals(withNext));
    }

    @Test
    public void hashCode_consistencyWithEquals() {
        Node n1 = new Node(Type.LITERAL, "same");
        Node n2 = new Node(Type.LITERAL, "same");
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        Node n3 = new Node(Type.LITERAL, "different");
        assertNotEquals(n1, n3);
        // hashCodes may collide, but very unlikely for this simple case.
        assertNotEquals(n1.hashCode(), n3.hashCode());
    }

    @Test
    public void dump_printsCorrectStructure() {
        // Build chain: node1 -> node2 -> node3
        Node node1 = new Node(Type.LITERAL, "one");
        Node node2 = new Node(Type.LITERAL, "two");
        Node node3 = new Node(Type.LITERAL, "three");
        node1.append(node2);
        node2.append(node3);

        // Capture System.out
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));

        try {
            node1.dump();
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString().trim();

        // Expected format:
        // Node{type=LITERAL, payload='one'} -> Node{type=LITERAL, payload='two'} -> Node{type=LITERAL, payload='three'} ->  null
        String expected = "Node{type=LITERAL, payload='one'} -> " +
                          "Node{type=LITERAL, payload='two'} -> " +
                          "Node{type=LITERAL, payload='three'} ->  null";

        assertEquals(expected, output);
    }

    @Test
    public void recursive_buildsStringCorrectly() {
        // Build a small chain to use recursive directly
        Node n1 = literal("first");
        Node n2 = literal("second");
        n1.append(n2);

        StringBuilder sb = new StringBuilder();
        n1.recursive(n1, sb);
        String expected = "Node{type=LITERAL, payload='first'} --> Node{type=LITERAL, payload='second'} --> null ";
        assertEquals(expected, sb.toString());
    }
}
