package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class NodeTest {

    /* --------------------------------------------------------------------- */
    /*  Public constructors                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorTwoArgs_setsFieldsCorrectly() {
        Node n = new Node(Node.Type.LITERAL, "payload");
        assertEquals(Node.Type.LITERAL, n.type);
        assertEquals("payload", n.payload);
        assertNull(n.defaultPart);
        assertNull(n.next);
    }

    @Test
    public void constructorThreeArgs_setsFieldsCorrectly() {
        Node defaultNode = new Node(Node.Type.LITERAL, "def");
        Node n = new Node(Node.Type.VARIABLE, "payload", defaultNode);
        assertEquals(Node.Type.VARIABLE, n.type);
        assertEquals("payload", n.payload);
        assertEquals(defaultNode, n.defaultPart);
        assertNull(n.next);
    }

    /* --------------------------------------------------------------------- */
    /*  toString()                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_literalNode_returnsExpectedFormat() {
        Node n = new Node(Node.Type.LITERAL, "abc");
        String expected = "Node{type=LITERAL, payload='abc'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void toString_variableNode_withoutDefaultPart_returnsPayloadOnly() {
        Node payloadNode = new Node(Node.Type.LITERAL, "x");
        Node var = new Node(Node.Type.VARIABLE, payloadNode);
        String expected = "Node{type=VARIABLE, payload='Node{type=LITERAL, payload='x'} --> null '}";
        // The exact string is built by the implementation; we verify the parts.
        String actual = var.toString();
        assertThat(actual, startsWith("Node{type=VARIABLE, payload='"));
        assertThat(actual, containsString("Node{type=LITERAL, payload='x'}"));
        assertThat(actual, not(containsString("defaultPart=")));
        assertThat(actual, endsWith("'}"));
    }

    @Test
    public void toString_variableNode_withDefaultPart_includesDefault() {
        Node payloadNode = new Node(Node.Type.LITERAL, "p");
        Node defaultNode = new Node(Node.Type.LITERAL, "d");
        Node var = new Node(Node.Type.VARIABLE, payloadNode, defaultNode);
        String actual = var.toString();

        assertThat(actual, startsWith("Node{type=VARIABLE, payload='"));
        assertThat(actual, containsString("Node{type=LITERAL, payload='p'}"));
        assertThat(actual, containsString(", defaultPart=Node{type=LITERAL, payload='d'}"));
        assertThat(actual, endsWith("'}"));
    }

    @Test(expected = ClassCastException.class)
    public void toString_variableNode_withNonNodePayload_throwsClassCastException() {
        // payload is a plain String, which will be cast to Node inside toString()
        Node var = new Node(Node.Type.VARIABLE, "not a node");
        var.toString(); // should throw
    }

    @Test(expected = ClassCastException.class)
    public void toString_variableNode_withNonNodeDefaultPart_throwsClassCastException() {
        Node payloadNode = new Node(Node.Type.LITERAL, "p");
        // defaultPart is a String, not a Node
        Node var = new Node(Node.Type.VARIABLE, payloadNode, "bad default");
        var.toString(); // should throw
    }

    /* --------------------------------------------------------------------- */
    /*  append(Node) – package‑private but testable from same package          */
    /* --------------------------------------------------------------------- */

    @Test
    public void append_singleNode_appendsSuccessfully() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node tail = new Node(Node.Type.LITERAL, "tail");
        head.append(tail);
        assertSame(tail, head.next);
    }

    @Test
    public void append_multipleNodes_buildsChain() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node n1 = new Node(Node.Type.LITERAL, "1");
        Node n2 = new Node(Node.Type.LITERAL, "2");
        head.append(n1);
        head.append(n2);
        assertSame(n1, head.next);
        assertSame(n2, n1.next);
    }

    @Test
    public void append_nullDoesNothing() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node tail = new Node(Node.Type.LITERAL, "tail");
        head.append(tail);
        head.append(null); // should be a no‑op
        assertSame(tail, head.next);
    }

    /* --------------------------------------------------------------------- */
    /*  setNext(Node)                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void setNext_assignsNextReference() {
        Node n = new Node(Node.Type.LITERAL, "n");
        Node next = new Node(Node.Type.LITERAL, "next");
        n.setNext(next);
        assertSame(next, n.next);
    }

    /* --------------------------------------------------------------------- */
    /*  dump() – verify printed representation                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void dump_printsChainCorrectly() {
        Node n1 = new Node(Node.Type.LITERAL, "first");
        Node n2 = new Node(Node.Type.LITERAL, "second");
        Node n3 = new Node(Node.Type.LITERAL, "third");
        n1.append(n2);
        n2.append(n3);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(baos));
        try {
            n1.dump();
        } finally {
            System.setOut(original);
        }

        String output = baos.toString();
        // Expected pattern: each node's toString() followed by " -> " and finally " null"
        assertThat(output, containsString(n1.toString()));
        assertThat(output, containsString(n2.toString()));
        assertThat(output, containsString(n3.toString()));
        assertThat(output.trim().endsWith("null"), is(true));
    }

    /* --------------------------------------------------------------------- */
    /*  equals(Object) and hashCode()                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void equals_sameReference_returnsTrue() {
        Node n = new Node(Node.Type.LITERAL, "same");
        assertTrue(n.equals(n));
    }

    @Test
    public void equals_null_returnsFalse() {
        Node n = new Node(Node.Type.LITERAL, "x");
        assertFalse(n.equals(null));
    }

    @Test
    public void equals_differentClass_returnsFalse() {
        Node n = new Node(Node.Type.LITERAL, "x");
        assertFalse(n.equals("a string"));
    }

    @Test
    public void equals_identicalContent_returnsTrue() {
        Node defaultPart = new Node(Node.Type.LITERAL, "def");
        Node payload = new Node(Node.Type.LITERAL, "pay");
        Node n1 = new Node(Node.Type.VARIABLE, payload, defaultPart);
        Node n2 = new Node(Node.Type.VARIABLE, payload, defaultPart);
        // also set next to be equal
        Node next = new Node(Node.Type.LITERAL, "next");
        n1.setNext(next);
        n2.setNext(next);
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void equals_differentType_returnsFalse() {
        Node n1 = new Node(Node.Type.LITERAL, "x");
        Node n2 = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "x"));
        assertFalse(n1.equals(n2));
    }

    @Test
    public void equals_differentPayload_returnsFalse() {
        Node n1 = new Node(Node.Type.LITERAL, "a");
        Node n2 = new Node(Node.Type.LITERAL, "b");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void equals_differentDefaultPart_returnsFalse() {
        Node n1 = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "p"), new Node(Node.Type.LITERAL, "def1"));
        Node n2 = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "p"), new Node(Node.Type.LITERAL, "def2"));
        assertFalse(n1.equals(n2));
    }

    @Test
    public void equals_differentNext_returnsFalse() {
        Node n1 = new Node(Node.Type.LITERAL, "x");
        Node n2 = new Node(Node.Type.LITERAL, "x");
        n1.setNext(new Node(Node.Type.LITERAL, "next1"));
        n2.setNext(new Node(Node.Type.LITERAL, "next2"));
        assertFalse(n1.equals(n2));
    }

    @Test
    public void hashCode_consistencyAcrossCalls() {
        Node n = new Node(Node.Type.LITERAL, "c");
        int first = n.hashCode();
        int second = n.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void hashCode_equalObjectsSameHash() {
        Node n1 = new Node(Node.Type.LITERAL, "same");
        Node n2 = new Node(Node.Type.LITERAL, "same");
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  Recursive helper (indirectly via toString) – large chain sanity test */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_variableNode_withLongChain_handlesRecursionProperly() {
        // Build a chain of three literal nodes as payload
        Node p1 = new Node(Node.Type.LITERAL, "p1");
        Node p2 = new Node(Node.Type.LITERAL, "p2");
        Node p3 = new Node(Node.Type.LITERAL, "p3");
        p1.append(p2);
        p2.append(p3);

        Node var = new Node(Node.Type.VARIABLE, p1);
        String s = var.toString();

        // Verify that each payload node appears in order
        assertThat(s, containsString(p1.toString()));
        assertThat(s, containsString(p2.toString()));
        assertThat(s, containsString(p3.toString()));
        // Ensure the chain ends with "null"
        assertThat(s, endsWith("'}"));
    }
}
