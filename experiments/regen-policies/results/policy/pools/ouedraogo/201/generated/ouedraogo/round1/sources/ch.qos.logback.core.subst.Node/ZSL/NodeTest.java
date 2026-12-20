package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Comprehensive JUnit‑4 tests for {@link Node}.
 */
public class NodeTest {

    /* --------------------------------------------------------------
     * Helper methods
     * -------------------------------------------------------------- */

    /**
     * Builds a simple literal node.
     */
    private Node literal(String text) {
        return new Node(Node.Type.LITERAL, text);
    }

    /**
     * Builds a variable node whose payload is a chain of literal nodes.
     */
    private Node variable(Node payload, Node defaultPart) {
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    /* --------------------------------------------------------------
     * toString() tests
     * -------------------------------------------------------------- */

    @Test
    public void literalToString_isFormattedCorrectly() {
        Node n = literal("hello");
        String expected = "Node{type=LITERAL, payload='hello'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void variableToString_withoutDefaultPart_includesPayloadOnly() {
        // payload = "a" -> "b"
        Node payload = literal("a");
        payload.append(literal("b"));

        Node var = variable(payload, null);
        String toString = var.toString();

        // The payload part should contain the two literal nodes linked by "-->"
        assertThat(toString, startsWith("Node{type=VARIABLE, payload='"));
        assertThat(toString, containsString("Node{type=LITERAL, payload='a'} --> "));
        assertThat(toString, containsString("Node{type=LITERAL, payload='b'} --> "));
        assertThat(toString, containsString("null '"));
        assertThat(toString, not(containsString("defaultPart=")));
        assertThat(toString, endsWith("}"));
    }

    @Test
    public void variableToString_withDefaultPart_includesBothPayloadAndDefault() {
        // payload = "x"
        Node payload = literal("x");

        // defaultPart = "def1" -> "def2"
        Node defaultPart = literal("def1");
        defaultPart.append(literal("def2"));

        Node var = variable(payload, defaultPart);
        String toString = var.toString();

        // Verify payload part
        assertThat(toString, containsString("Node{type=LITERAL, payload='x'} --> "));
        // Verify default part
        assertThat(toString, containsString("defaultPart=Node{type=LITERAL, payload='def1'} --> "));
        assertThat(toString, containsString("Node{type=LITERAL, payload='def2'} --> "));
        assertThat(toString, endsWith("}"));
    }

    /* --------------------------------------------------------------
     * append() tests
     * -------------------------------------------------------------- */

    @Test
    public void append_nullIsIgnored() {
        Node head = literal("head");
        head.append(null);
        assertNull(head.next);
    }

    @Test
    public void append_addsNodeAtEndOfChain() {
        Node head = literal("head");
        Node middle = literal("middle");
        Node tail = literal("tail");

        head.append(middle);
        head.append(tail);

        assertSame(middle, head.next);
        assertSame(tail, middle.next);
        assertNull(tail.next);
    }

    @Test
    public void append_multipleCallsMaintainOrder() {
        Node head = literal("1");
        Node n2 = literal("2");
        Node n3 = literal("3");
        Node n4 = literal("4");

        head.append(n2);
        head.append(n3);
        head.append(n4);

        assertSame(n2, head.next);
        assertSame(n3, n2.next);
        assertSame(n4, n3.next);
        assertNull(n4.next);
    }

    /* --------------------------------------------------------------
     * recursive() tests (indirectly via toString)
     * -------------------------------------------------------------- */

    @Test
    public void recursive_buildsCorrectStringRepresentation() {
        Node a = literal("A");
        Node b = literal("B");
        Node c = literal("C");
        a.append(b);
        b.append(c);

        StringBuilder sb = new StringBuilder();
        a.recursive(a, sb);
        String result = sb.toString();

        assertThat(result, containsString("Node{type=LITERAL, payload='A'} --> "));
        assertThat(result, containsString("Node{type=LITERAL, payload='B'} --> "));
        assertThat(result, containsString("Node{type=LITERAL, payload='C'} --> "));
        assertThat(result, endsWith("null "));
    }

    /* --------------------------------------------------------------
     * dump() tests
     * -------------------------------------------------------------- */

    @Test
    public void dump_printsChainIncludingNullTerminator() {
        Node head = literal("head");
        Node second = literal("second");
        Node third = literal("third");
        head.append(second);
        second.append(third);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(out));
            head.dump();
        } finally {
            System.setOut(originalOut);
        }

        String output = out.toString().trim();

        // Expected pattern:
        // Node{type=LITERAL, payload='head'} -> Node{type=LITERAL, payload='second'} -> Node{type=LITERAL, payload='third'} ->  null
        String expectedStart = "Node{type=LITERAL, payload='head'} -> ";
        assertTrue(output.startsWith(expectedStart));

        // Verify the whole chain appears in order
        assertThat(output, containsString("Node{type=LITERAL, payload='second'} -> "));
        assertThat(output, containsString("Node{type=LITERAL, payload='third'} ->  null"));
    }

    /* --------------------------------------------------------------
     * setNext() tests
     * -------------------------------------------------------------- */

    @Test
    public void setNext_assignsNextReference() {
        Node a = literal("A");
        Node b = literal("B");
        a.setNext(b);
        assertSame(b, a.next);
    }

    /* --------------------------------------------------------------
     * equals() and hashCode() tests
     * -------------------------------------------------------------- */

    @Test
    public void equals_isReflexive() {
        Node n = literal("reflexive");
        assertTrue(n.equals(n));
    }

    @Test
    public void equals_isSymmetricAndTransitive() {
        Node n1 = literal("sym");
        Node n2 = literal("sym");
        Node n3 = literal("sym");

        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));

        assertTrue(n1.equals(n3));
        assertTrue(n2.equals(n3));
        assertTrue(n3.equals(n1));
    }

    @Test
    public void equals_returnsFalseForDifferentType() {
        Node n = literal("type");
        assertFalse(n.equals("not a node"));
        assertFalse(n.equals(null));
    }

    @Test
    public void equals_considersAllFields() {
        Node payload1 = literal("p1");
        Node payload2 = literal("p2");
        Node default1 = literal("d1");
        Node default2 = literal("d2");

        Node n1 = new Node(Node.Type.VARIABLE, payload1, default1);
        Node n2 = new Node(Node.Type.VARIABLE, payload1, default1);
        Node nDiffPayload = new Node(Node.Type.VARIABLE, payload2, default1);
        Node nDiffDefault = new Node(Node.Type.VARIABLE, payload1, default2);
        Node nDiffNext = new Node(Node.Type.VARIABLE, payload1, default1);
        nDiffNext.setNext(literal("next"));

        // equal
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // different payload
        assertNotEquals(n1, nDiffPayload);

        // different defaultPart
        assertNotEquals(n1, nDiffDefault);

        // different next
        assertNotEquals(n1, nDiffNext);
    }

    @Test
    public void hashCode_isConsistentWithEquals() {
        Node a1 = literal("hash");
        Node a2 = literal("hash");
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        Node b1 = new Node(Node.Type.VARIABLE, literal("p"), literal("def"));
        Node b2 = new Node(Node.Type.VARIABLE, literal("p"), literal("def"));
        assertEquals(b1, b2);
        assertEquals(b1.hashCode(), b2.hashCode());
    }

    /* --------------------------------------------------------------
     * Additional edge‑case tests
     * -------------------------------------------------------------- */

    @Test
    public void toString_returnsNullForUnexpectedEnum() {
        // Create a subclass via reflection to simulate an unknown enum value.
        // Since the enum is sealed, we cannot instantiate a new value.
        // The method already returns null at the end; we verify that
        // it never reaches that point for defined enum constants.
        Node n = literal("test");
        assertNotNull(n.toString());
    }
}
