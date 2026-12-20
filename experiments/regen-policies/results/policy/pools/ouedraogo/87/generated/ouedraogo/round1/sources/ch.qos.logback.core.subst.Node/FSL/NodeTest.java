package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class NodeTest {

    /* ------------------------------------------------------------
     *  Constructor & basic getters (via reflection of fields)
     * ------------------------------------------------------------ */
    @Test
    public void constructor_initializesFieldsCorrectly() {
        Node literal = new Node(Node.Type.LITERAL, "hello");
        assertEquals(Node.Type.LITERAL, literal.type);
        assertEquals("hello", literal.payload);
        assertNull(literal.defaultPart);
        assertNull(literal.next);

        Node variable = new Node(Node.Type.VARIABLE, "world", "default");
        assertEquals(Node.Type.VARIABLE, variable.type);
        assertEquals("world", variable.payload);
        assertEquals("default", variable.defaultPart);
        assertNull(variable.next);
    }

    /* ------------------------------------------------------------
     *  append()
     * ------------------------------------------------------------ */
    @Test
    public void append_nullDoesNothing() {
        Node head = new Node(Node.Type.LITERAL, "head");
        head.append(null);
        assertNull(head.next);
    }

    @Test
    public void append_addsNodeAtEndOfChain() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node second = new Node(Node.Type.LITERAL, "second");
        Node third = new Node(Node.Type.LITERAL, "third");

        head.append(second);
        head.append(third);

        assertSame(second, head.next);
        assertSame(third, head.next.next);
        assertNull(third.next);
    }

    /* ------------------------------------------------------------
     *  setNext()
     * ------------------------------------------------------------ */
    @Test
    public void setNext_assignsNextReference() {
        Node a = new Node(Node.Type.LITERAL, "a");
        Node b = new Node(Node.Type.LITERAL, "b");
        a.setNext(b);
        assertSame(b, a.next);
    }

    /* ------------------------------------------------------------
     *  recursive() – exercised indirectly via toString()
     * ------------------------------------------------------------ */
    @Test
    public void recursive_buildsCorrectStringRepresentation() {
        Node n1 = new Node(Node.Type.LITERAL, "one");
        Node n2 = new Node(Node.Type.LITERAL, "two");
        n1.setNext(n2);

        StringBuilder sb = new StringBuilder();
        n1.recursive(n1, sb);
        String result = sb.toString();

        // Expect two node strings followed by "null "
        assertThat(result, containsString("Node{type=LITERAL, payload='one'} --> "));
        assertThat(result, containsString("Node{type=LITERAL, payload='two'} --> "));
        assertThat(result, endsWith("null "));
    }

    /* ------------------------------------------------------------
     *  toString() for LITERAL
     * ------------------------------------------------------------ */
    @Test
    public void toString_literalNodeFormat() {
        Node n = new Node(Node.Type.LITERAL, "value");
        String s = n.toString();
        assertEquals("Node{type=LITERAL, payload='value'}", s);
    }

    /* ------------------------------------------------------------
     *  toString() for VARIABLE with payload chain and defaultPart chain
     * ------------------------------------------------------------ */
    @Test
    public void toString_variableNodeWithPayloadAndDefaultPart() {
        // payload chain: p1 -> p2
        Node p1 = new Node(Node.Type.LITERAL, "p1");
        Node p2 = new Node(Node.Type.LITERAL, "p2");
        p1.setNext(p2);

        // default part chain: d1
        Node d1 = new Node(Node.Type.LITERAL, "d1");

        Node var = new Node(Node.Type.VARIABLE, p1, d1);

        String s = var.toString();

        // The payload part should contain the recursive representation of p1 and p2
        assertThat(s, containsString("type=VARIABLE"));
        assertThat(s, containsString("payload='Node{type=LITERAL, payload='p1'} --> Node{type=LITERAL, payload='p2'} --> null "));
        // The default part should be present
        assertThat(s, containsString(", defaultPart=Node{type=LITERAL, payload='d1'} --> null "));
        // Ends with '}'
        assertTrue(s.endsWith("}"));
    }

    @Test
    public void toString_variableNodeWithoutDefaultPart() {
        Node payload = new Node(Node.Type.LITERAL, "onlyPayload");
        Node var = new Node(Node.Type.VARIABLE, payload, null);
        String s = var.toString();

        assertThat(s, containsString("type=VARIABLE"));
        assertThat(s, containsString("payload='Node{type=LITERAL, payload='onlyPayload'} --> null "));
        assertFalse(s.contains("defaultPart"));
    }

    /* ------------------------------------------------------------
     *  dump()
     * ------------------------------------------------------------ */
    @Test
    public void dump_printsFullChain() {
        Node n1 = new Node(Node.Type.LITERAL, "first");
        Node n2 = new Node(Node.Type.LITERAL, "second");
        Node n3 = new Node(Node.Type.LITERAL, "third");
        n1.append(n2);
        n2.append(n3);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            n1.dump();
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString();

        // Expected pattern: each node's toString followed by " -> " and finally " null"
        assertThat(output, containsString("Node{type=LITERAL, payload='first'} -> "));
        assertThat(output, containsString("Node{type=LITERAL, payload='second'} -> "));
        assertThat(output, containsString("Node{type=LITERAL, payload='third'} -> "));
        assertThat(output.trim(), endsWith("null"));
    }

    /* ------------------------------------------------------------
     *  equals() and hashCode()
     * ------------------------------------------------------------ */
    @Test
    public void equals_reflexiveSymmetricTransitive() {
        Node a = new Node(Node.Type.LITERAL, "x");
        Node b = new Node(Node.Type.LITERAL, "x");
        Node c = new Node(Node.Type.LITERAL, "x");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equals_considersAllFields() {
        Node base = new Node(Node.Type.VARIABLE, "payload", "def");
        Node same = new Node(Node.Type.VARIABLE, "payload", "def");
        Node diffType = new Node(Node.Type.LITERAL, "payload", "def");
        Node diffPayload = new Node(Node.Type.VARIABLE, "other", "def");
        Node diffDefault = new Node(Node.Type.VARIABLE, "payload", "other");
        Node diffNext = new Node(Node.Type.VARIABLE, "payload", "def");
        diffNext.setNext(new Node(Node.Type.LITERAL, "next"));

        assertTrue(base.equals(same));
        assertFalse(base.equals(diffType));
        assertFalse(base.equals(diffPayload));
        assertFalse(base.equals(diffDefault));
        assertFalse(base.equals(diffNext));
        assertFalse(base.equals(null));
        assertFalse(base.equals("someString"));
    }

    @Test
    public void hashCode_consistentWithEquals() {
        Node n1 = new Node(Node.Type.LITERAL, "a");
        Node n2 = new Node(Node.Type.LITERAL, "a");
        Node n3 = new Node(Node.Type.LITERAL, "b");

        assertEquals(n1.hashCode(), n2.hashCode());
        assertNotEquals(n1.hashCode(), n3.hashCode());
    }

    @Test
    public void equals_and_hashCode_withChainedNext() {
        Node head1 = new Node(Node.Type.LITERAL, "head");
        Node tail1 = new Node(Node.Type.LITERAL, "tail");
        head1.append(tail1);

        Node head2 = new Node(Node.Type.LITERAL, "head");
        Node tail2 = new Node(Node.Type.LITERAL, "tail");
        head2.append(tail2);

        assertTrue(head1.equals(head2));
        assertEquals(head1.hashCode(), head2.hashCode());

        // Change tail payload
        tail2.payload = "different";
        assertFalse(head1.equals(head2));
        assertNotEquals(head1.hashCode(), head2.hashCode());
    }
}
