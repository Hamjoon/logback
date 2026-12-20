package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class NodeTest {

    @Test
    public void testLiteralNodeToString() {
        Node n = new Node(Node.Type.LITERAL, "literalValue");
        String expected = "Node{type=LITERAL, payload='literalValue'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void testVariableNodeToStringWithoutDefault() {
        // payload is a chain of two literal nodes
        Node payloadHead = new Node(Node.Type.LITERAL, "p1");
        Node payloadSecond = new Node(Node.Type.LITERAL, "p2");
        payloadHead.setNext(payloadSecond);

        Node varNode = new Node(Node.Type.VARIABLE, payloadHead);
        // expected payload string from recursive()
        String payloadString = payloadHead.toString() + " --> " + payloadSecond.toString() + " --> null ";
        String expected = "Node{type=VARIABLE, payload='" + payloadString + "'}";
        assertEquals(expected, varNode.toString());
    }

    @Test
    public void testVariableNodeToStringWithDefault() {
        // payload chain
        Node payload = new Node(Node.Type.LITERAL, "payload");
        // default part chain (two nodes)
        Node defHead = new Node(Node.Type.LITERAL, "def1");
        Node defSecond = new Node(Node.Type.LITERAL, "def2");
        defHead.setNext(defSecond);

        Node varNode = new Node(Node.Type.VARIABLE, payload, defHead);

        // Build expected strings using the same recursive logic
        StringBuilder payloadBuf = new StringBuilder();
        varNode.recursive(payload, payloadBuf);
        StringBuilder defaultBuf = new StringBuilder();
        varNode.recursive(defHead, defaultBuf);

        String expected = "Node{type=VARIABLE, payload='" + payloadBuf.toString() + "', defaultPart=" + defaultBuf.toString() + "}";
        assertEquals(expected, varNode.toString());
    }

    @Test
    public void testAppendAddsNodeAtEnd() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node middle = new Node(Node.Type.LITERAL, "middle");
        Node tail = new Node(Node.Type.LITERAL, "tail");

        head.append(middle);
        head.append(tail);

        assertSame(middle, head.next);
        assertSame(tail, middle.next);
        assertNull(tail.next);
    }

    @Test
    public void testAppendNullDoesNothing() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node next = new Node(Node.Type.LITERAL, "next");
        head.append(next);
        head.append(null); // should be ignored
        assertSame(next, head.next);
    }

    @Test
    public void testRecursiveProducesCorrectString() {
        Node n1 = new Node(Node.Type.LITERAL, "first");
        Node n2 = new Node(Node.Type.LITERAL, "second");
        Node n3 = new Node(Node.Type.LITERAL, "third");
        n1.setNext(n2);
        n2.setNext(n3);

        StringBuilder sb = new StringBuilder();
        n1.recursive(n1, sb);
        String expected = n1.toString() + " --> " +
                          n2.toString() + " --> " +
                          n3.toString() + " --> null ";
        assertEquals(expected, sb.toString());
    }

    @Test
    public void testDumpPrintsChainCorrectly() {
        // Capture System.out
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            Node n1 = new Node(Node.Type.LITERAL, "A");
            Node n2 = new Node(Node.Type.LITERAL, "B");
            Node n3 = new Node(Node.Type.LITERAL, "C");
            n1.setNext(n2);
            n2.setNext(n3);

            n1.dump();

            String expected = n1.toString() + " -> " +
                    n2.toString() + " -> " +
                    n3.toString() + " ->  null";
            // dump does not add newline, so compare raw output
            assertEquals(expected, outContent.toString().trim());
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    public void testSetNextUpdatesReference() {
        Node first = new Node(Node.Type.LITERAL, "first");
        Node second = new Node(Node.Type.LITERAL, "second");
        first.setNext(second);
        assertSame(second, first.next);
    }

    @Test
    public void testEqualsAndHashCodeReflexiveAndSymmetric() {
        Node a1 = new Node(Node.Type.LITERAL, "value");
        Node a2 = new Node(Node.Type.LITERAL, "value");
        // add a next node to both
        Node next1 = new Node(Node.Type.LITERAL, "next");
        Node next2 = new Node(Node.Type.LITERAL, "next");
        a1.setNext(next1);
        a2.setNext(next2);

        // Reflexive
        assertTrue(a1.equals(a1));

        // Symmetric
        assertTrue(a1.equals(a2));
        assertTrue(a2.equals(a1));

        // hashCode consistency
        assertEquals(a1.hashCode(), a2.hashCode());
    }

    @Test
    public void testEqualsDetectsDifferences() {
        Node base = new Node(Node.Type.LITERAL, "base");
        Node diffType = new Node(Node.Type.VARIABLE, "base");
        Node diffPayload = new Node(Node.Type.LITERAL, "different");
        Node diffNext = new Node(Node.Type.LITERAL, "base");
        diffNext.setNext(new Node(Node.Type.LITERAL, "extra"));

        assertFalse(base.equals(diffType));
        assertFalse(base.equals(diffPayload));
        assertFalse(base.equals(diffNext));

        // also test against null and other class
        assertFalse(base.equals(null));
        assertFalse(base.equals("some string"));
    }

    @Test
    public void testHashCodeConsistencyWithChanges() {
        Node n = new Node(Node.Type.LITERAL, "x");
        int hash1 = n.hashCode();
        // change payload (via new node) – need to create a new node because payload is final reference
        Node n2 = new Node(Node.Type.LITERAL, "y");
        assertNotEquals(hash1, n2.hashCode());
    }
}
