package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.Node.Type;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NodeTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @Before
    public void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    /* ---------- Constructor Tests ---------- */

    @Test
    public void testLiteralConstructorSetsFields() {
        Node n = new Node(Type.LITERAL, "hello");
        assertEquals(Type.LITERAL, n.type);
        assertEquals("hello", n.payload);
        assertNull(n.defaultPart);
        assertNull(n.next);
    }

    @Test
    public void testVariableConstructorWithDefaultPart() {
        Node defaultNode = new Node(Type.LITERAL, "default");
        Node varNode = new Node(Type.VARIABLE, "payload", defaultNode);
        assertEquals(Type.VARIABLE, varNode.type);
        assertEquals("payload", varNode.payload);
        assertEquals(defaultNode, varNode.defaultPart);
        assertNull(varNode.next);
    }

    /* ---------- append() Tests ---------- */

    @Test
    public void testAppendNullDoesNothing() {
        Node head = new Node(Type.LITERAL, "head");
        head.append(null);
        assertNull(head.next);
    }

    @Test
    public void testAppendSingleNode() {
        Node head = new Node(Type.LITERAL, "head");
        Node tail = new Node(Type.LITERAL, "tail");
        head.append(tail);
        assertSame(tail, head.next);
    }

    @Test
    public void testAppendToEndOfChain() {
        Node n1 = new Node(Type.LITERAL, "1");
        Node n2 = new Node(Type.LITERAL, "2");
        Node n3 = new Node(Type.LITERAL, "3");
        n1.append(n2);
        n1.append(n3); // should attach after n2
        assertSame(n2, n1.next);
        assertSame(n3, n2.next);
    }

    /* ---------- toString() Tests ---------- */

    @Test
    public void testToStringLiteral() {
        Node n = new Node(Type.LITERAL, "abc");
        String expected = "Node{type=LITERAL, payload='abc'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void testToStringVariableWithoutDefault() {
        Node payload = new Node(Type.LITERAL, "p");
        Node var = new Node(Type.VARIABLE, payload);
        String expected = "Node{type=VARIABLE, payload='Node{type=LITERAL, payload='p'}'}";
        assertEquals(expected, var.toString());
    }

    @Test
    public void testToStringVariableWithDefault() {
        Node payload = new Node(Type.LITERAL, "p");
        Node def = new Node(Type.LITERAL, "d");
        Node var = new Node(Type.VARIABLE, payload, def);
        // The default part is rendered via recursive, which adds " --> null " at the end
        String expected = "Node{type=VARIABLE, payload='Node{type=LITERAL, payload='p'}'}" +
                ", defaultPart=Node{type=LITERAL, payload='d'} --> null ";
        assertEquals(expected, var.toString());
    }

    /* ---------- dump() Tests ---------- */

    @Test
    public void testDumpSingleNode() {
        Node n = new Node(Type.LITERAL, "x");
        n.dump();
        String output = outContent.toString().trim();
        assertThat(output, containsString("Node{type=LITERAL, payload='x'}"));
        assertThat(output, endsWith("null"));
    }

    @Test
    public void testDumpChain() {
        Node n1 = new Node(Type.LITERAL, "a");
        Node n2 = new Node(Type.LITERAL, "b");
        Node n3 = new Node(Type.LITERAL, "c");
        n1.append(n2);
        n1.append(n3);
        n1.dump();
        String out = outContent.toString().replaceAll("\\s+", " ").trim();
        // Expected pattern: node1 -> node2 -> node3 -> null
        assertThat(out, containsString("Node{type=LITERAL, payload='a'}"));
        assertThat(out, containsString("Node{type=LITERAL, payload='b'}"));
        assertThat(out, containsString("Node{type=LITERAL, payload='c'}"));
        assertThat(out, endsWith("null"));
    }

    /* ---------- recursive() indirect test via toString(VARIABLE) ---------- */

    @Test
    public void testRecursiveCreatesCorrectString() {
        Node inner1 = new Node(Type.LITERAL, "i1");
        Node inner2 = new Node(Type.LITERAL, "i2");
        inner1.append(inner2);
        Node var = new Node(Type.VARIABLE, inner1);
        // toString triggers recursive on payload
        String result = var.toString();
        // Should contain both inner nodes in order, each followed by " --> "
        assertThat(result, containsString("Node{type=LITERAL, payload='i1'} --> Node{type=LITERAL, payload='i2'} --> null "));
    }

    /* ---------- setNext() Tests ---------- */

    @Test
    public void testSetNextReplacesExisting() {
        Node n1 = new Node(Type.LITERAL, "first");
        Node n2 = new Node(Type.LITERAL, "second");
        Node n3 = new Node(Type.LITERAL, "third");
        n1.setNext(n2);
        assertSame(n2, n1.next);
        n1.setNext(n3);
        assertSame(n3, n1.next);
    }

    /* ---------- equals() Tests ---------- */

    @Test
    public void testEqualsReflexive() {
        Node n = new Node(Type.LITERAL, "x");
        assertTrue(n.equals(n));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        Node a = new Node(Type.LITERAL, "x");
        Node b = new Node(Type.LITERAL, "x");
        Node c = new Node(Type.LITERAL, "x");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertTrue(a.equals(c));
        assertTrue(b.equals(c));
        assertTrue(c.equals(a));
    }

    @Test
    public void testEqualsDifferentType() {
        Node n = new Node(Type.LITERAL, "x");
        assertFalse(n.equals("not a node"));
    }

    @Test
    public void testEqualsNull() {
        Node n = new Node(Type.LITERAL, "x");
        assertFalse(n.equals(null));
    }

    @Test
    public void testEqualsDifferentPayload() {
        Node n1 = new Node(Type.LITERAL, "x");
        Node n2 = new Node(Type.LITERAL, "y");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentDefaultPart() {
        Node payload = new Node(Type.LITERAL, "p");
        Node def1 = new Node(Type.LITERAL, "d1");
        Node def2 = new Node(Type.LITERAL, "d2");
        Node v1 = new Node(Type.VARIABLE, payload, def1);
        Node v2 = new Node(Type.VARIABLE, payload, def2);
        assertFalse(v1.equals(v2));
    }

    @Test
    public void testEqualsDifferentNextChain() {
        Node head1 = new Node(Type.LITERAL, "h");
        Node head2 = new Node(Type.LITERAL, "h");
        Node tail = new Node(Type.LITERAL, "t");
        head1.append(tail);
        // head2 has no next
        assertFalse(head1.equals(head2));
        // make them equal by adding same tail
        head2.append(new Node(Type.LITERAL, "t"));
        assertTrue(head1.equals(head2));
    }

    /* ---------- hashCode() Tests ---------- */

    @Test
    public void testHashCodeConsistencyWithEquals() {
        Node n1 = new Node(Type.LITERAL, "same");
        Node n2 = new Node(Type.LITERAL, "same");
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenFieldsDiffer() {
        Node n1 = new Node(Type.LITERAL, "a");
        Node n2 = new Node(Type.LITERAL, "b");
        assertNotEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCodeIncludesNextNode() {
        Node n1 = new Node(Type.LITERAL, "head");
        Node n2 = new Node(Type.LITERAL, "head");
        n1.append(new Node(Type.LITERAL, "next"));
        n2.append(new Node(Type.LITERAL, "next"));
        assertEquals(n1.hashCode(), n2.hashCode());

        // Change next of one node
        n2.next = new Node(Type.LITERAL, "different");
        assertNotEquals(n1.hashCode(), n2.hashCode());
    }
}
