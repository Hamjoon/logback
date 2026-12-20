package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class NodeTest {

    /* ----------------------------------------------------------------------
     * toString() for LITERAL nodes
     * ---------------------------------------------------------------------- */
    @Test
    public void literalNodeToString() {
        Node n = new Node(Node.Type.LITERAL, "hello");
        String s = n.toString();
        assertEquals("Node{type=LITERAL, payload='hello'}", s);
    }

    /* ----------------------------------------------------------------------
     * toString() for VARIABLE nodes without a default part
     * ---------------------------------------------------------------------- */
    @Test
    public void variableNodeToStringWithoutDefault() {
        Node payload = new Node(Node.Type.LITERAL, "payload");
        Node var = new Node(Node.Type.VARIABLE, payload);

        String s = var.toString();

        // The payload part is rendered by recursive()
        assertThat(s, startsWith("Node{type=VARIABLE, payload='"));
        assertThat(s, containsString("Node{type=LITERAL, payload='payload'} --> null "));
        assertThat(s, not(containsString("defaultPart")));
        assertThat(s, endsWith("'}"));
    }

    /* ----------------------------------------------------------------------
     * toString() for VARIABLE nodes with a default part
     * ---------------------------------------------------------------------- */
    @Test
    public void variableNodeToStringWithDefault() {
        Node payload = new Node(Node.Type.LITERAL, "payload");
        Node defaultPart = new Node(Node.Type.LITERAL, "def");
        Node var = new Node(Node.Type.VARIABLE, payload, defaultPart);

        String s = var.toString();

        assertThat(s, startsWith("Node{type=VARIABLE, payload='"));
        assertThat(s, containsString("Node{type=LITERAL, payload='payload'} --> null "));
        assertThat(s, containsString(", defaultPart="));
        assertThat(s, containsString("Node{type=LITERAL, payload='def'} --> null "));
        assertThat(s, endsWith("'}"));
    }

    /* ----------------------------------------------------------------------
     * append() – normal chaining and null‑argument handling
     * ---------------------------------------------------------------------- */
    @Test
    public void appendChainsNodesCorrectly() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node second = new Node(Node.Type.LITERAL, "second");
        Node third = new Node(Node.Type.LITERAL, "third");

        head.append(second);
        head.append(third);

        assertSame(second, head.next);
        assertSame(third, head.next.next);
        assertNull(third.next);
    }

    @Test
    public void appendIgnoresNullNode() {
        Node head = new Node(Node.Type.LITERAL, "head");
        head.append(null); // should be a no‑op
        assertNull(head.next);
    }

    /* ----------------------------------------------------------------------
     * recursive() – builds a StringBuilder representation of a chain
     * ---------------------------------------------------------------------- */
    @Test
    public void recursiveBuildsCorrectString() {
        Node n1 = new Node(Node.Type.LITERAL, "1");
        Node n2 = new Node(Node.Type.LITERAL, "2");
        Node n3 = new Node(Node.Type.LITERAL, "3");
        n1.setNext(n2);
        n2.setNext(n3);

        StringBuilder sb = new StringBuilder();
        n1.recursive(n1, sb);
        String result = sb.toString();

        // Expect: node1 --> node2 --> node3 --> null 
        assertThat(result, containsString("Node{type=LITERAL, payload='1'} --> "));
        assertThat(result, containsString("Node{type=LITERAL, payload='2'} --> "));
        assertThat(result, containsString("Node{type=LITERAL, payload='3'} --> null "));
    }

    /* ----------------------------------------------------------------------
     * dump() – prints the whole chain to System.out
     * ---------------------------------------------------------------------- */
    @Test
    public void dumpPrintsWholeChain() {
        Node n1 = new Node(Node.Type.LITERAL, "A");
        Node n2 = new Node(Node.Type.LITERAL, "B");
        Node n3 = new Node(Node.Type.LITERAL, "C");
        n1.setNext(n2);
        n2.setNext(n3);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(bos));

        try {
            n1.dump();
        } finally {
            System.setOut(originalOut);
        }

        String out = bos.toString();

        // The format is: node1.toString() -> node2.toString() -> node3.toString() ->  null
        assertThat(out, containsString(n1.toString()));
        assertThat(out, containsString(" -> "));
        assertThat(out, containsString(n2.toString()));
        assertThat(out, containsString(n3.toString()));
        assertThat(out, endsWith(" null"));
    }

    /* ----------------------------------------------------------------------
     * equals() and hashCode() – equality contracts
     * ---------------------------------------------------------------------- */
    @Test
    public void equalsAndHashCodeWorkForSimpleNodes() {
        Node a = new Node(Node.Type.LITERAL, "x");
        Node b = new Node(Node.Type.LITERAL, "x");
        Node c = new Node(Node.Type.LITERAL, "y");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void equalsConsidersAllFields() {
        Node payload1 = new Node(Node.Type.LITERAL, "p");
        Node default1 = new Node(Node.Type.LITERAL, "d");
        Node next1 = new Node(Node.Type.LITERAL, "n");

        Node node1 = new Node(Node.Type.VARIABLE, payload1, default1);
        node1.setNext(next1);

        // Build an identical structure
        Node payload2 = new Node(Node.Type.LITERAL, "p");
        Node default2 = new Node(Node.Type.LITERAL, "d");
        Node next2 = new Node(Node.Type.LITERAL, "n");
        Node node2 = new Node(Node.Type.VARIABLE, payload2, default2);
        node2.setNext(next2);

        assertTrue(node1.equals(node2));
        assertEquals(node1.hashCode(), node2.hashCode());

        // Change one field – type
        Node nodeDiffType = new Node(Node.Type.LITERAL, payload2, default2);
        nodeDiffType.setNext(next2);
        assertFalse(node1.equals(nodeDiffType));

        // Change payload
        Node payloadDiff = new Node(Node.Type.LITERAL, "different");
        Node nodeDiffPayload = new Node(Node.Type.VARIABLE, payloadDiff, default2);
        nodeDiffPayload.setNext(next2);
        assertFalse(node1.equals(nodeDiffPayload));

        // Change default part
        Node defaultDiff = new Node(Node.Type.LITERAL, "different");
        Node nodeDiffDefault = new Node(Node.Type.VARIABLE, payload2, defaultDiff);
        nodeDiffDefault.setNext(next2);
        assertFalse(node1.equals(nodeDiffDefault));

        // Change next link
        Node nextDiff = new Node(Node.Type.LITERAL, "different");
        Node nodeDiffNext = new Node(Node.Type.VARIABLE, payload2, default2);
        nodeDiffNext.setNext(nextDiff);
        assertFalse(node1.equals(nodeDiffNext));
    }

    @Test
    public void equalsHandlesNullsGracefully() {
        Node n = new Node(Node.Type.LITERAL, "x");
        assertFalse(n.equals(null));
        assertFalse(n.equals("some string"));
    }
}
