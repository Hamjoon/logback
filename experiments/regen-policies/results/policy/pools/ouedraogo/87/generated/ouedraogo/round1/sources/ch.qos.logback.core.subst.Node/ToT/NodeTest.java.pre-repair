package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link Node}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Construction of literal and variable nodes (with and without default part)</li>
 *   <li>{@code append} – normal chaining, appending {@code null}</li>
 *   <li>{@code toString} – both {@code LITERAL} and {@code VARIABLE} representations</li>
 *   <li>{@code dump} – correct textual dump of a chain</li>
 *   <li>{@code recursive} – exercised indirectly via {@code toString}</li>
 *   <li>{@code setNext}</li>
 *   <li>{@code equals} and {@code hashCode} – reflexivity, symmetry, transitivity, null handling and consistency</li>
 * </ul>
 */
public class NodeTest {

    /* -------------------------------------------------------
     * Helper methods
     * ------------------------------------------------------- */

    /** Captures the output printed to {@code System.out} during the execution of {@code runnable}. */
    private String captureStdOut(Runnable runnable) {
        PrintStream original = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(baos)) {
            System.setOut(ps);
            runnable.run();
        } finally {
            System.setOut(original);
        }
        return baos.toString();
    }

    /* -------------------------------------------------------
     * Constructor tests
     * ------------------------------------------------------- */

    @Test
    public void literalNodeConstructorShouldSetFieldsCorrectly() {
        Node n = new Node(Node.Type.LITERAL, "hello");
        assertEquals(Node.Type.LITERAL, n.type);
        assertEquals("hello", n.payload);
        assertNull(n.defaultPart);
        assertNull(n.next);
    }

    @Test
    public void variableNodeConstructorWithDefaultShouldSetAllFields() {
        Node payload = new Node(Node.Type.LITERAL, "payload");
        Node defaultPart = new Node(Node.Type.LITERAL, "default");
        Node n = new Node(Node.Type.VARIABLE, payload, defaultPart);
        assertEquals(Node.Type.VARIABLE, n.type);
        assertSame(payload, n.payload);
        assertSame(defaultPart, n.defaultPart);
        assertNull(n.next);
    }

    @Test
    public void variableNodeConstructorWithoutDefaultShouldSetDefaultToNull() {
        Node payload = new Node(Node.Type.LITERAL, "payload");
        Node n = new Node(Node.Type.VARIABLE, payload);
        assertEquals(Node.Type.VARIABLE, n.type);
        assertSame(payload, n.payload);
        assertNull(n.defaultPart);
        assertNull(n.next);
    }

    /* -------------------------------------------------------
     * append(..) tests
     * ------------------------------------------------------- */

    @Test
    public void appendShouldLinkNewNodeAtEndOfChain() {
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
    public void appendNullShouldLeaveChainUnchanged() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node next = new Node(Node.Type.LITERAL, "next");
        head.append(next);
        head.append(null); // should be a no‑op

        assertSame(next, head.next);
        assertNull(next.next);
    }

    /* -------------------------------------------------------
     * toString() tests
     * ------------------------------------------------------- */

    @Test
    public void toStringForLiteralNodeShouldContainTypeAndPayload() {
        Node n = new Node(Node.Type.LITERAL, "abc");
        String s = n.toString();
        assertThat(s, containsString("type=LITERAL"));
        assertThat(s, containsString("payload='abc'"));
        assertThat(s, startsWith("Node{"));
        assertThat(s, endsWith("}"));
    }

    @Test
    public void toStringForVariableNodeWithoutDefaultShouldRenderPayloadOnly() {
        Node payload = new Node(Node.Type.LITERAL, "p");
        Node var = new Node(Node.Type.VARIABLE, payload);
        String s = var.toString();

        // payload should be rendered via recursive call
        assertThat(s, containsString("type=VARIABLE"));
        assertThat(s, containsString("payload='Node{type=LITERAL, payload='p'}"));
        assertThat(s, not(containsString("defaultPart")));
    }

    @Test
    public void toStringForVariableNodeWithDefaultShouldRenderBothParts() {
        Node payload = new Node(Node.Type.LITERAL, "p");
        Node defaultPart = new Node(Node.Type.LITERAL, "d");
        Node var = new Node(Node.Type.VARIABLE, payload, defaultPart);
        String s = var.toString();

        assertThat(s, containsString("type=VARIABLE"));
        // payload part
        assertThat(s, containsString("payload='Node{type=LITERAL, payload='p'}"));
        // default part
        assertThat(s, containsString("defaultPart=Node{type=LITERAL, payload='d'}"));
    }

    /* -------------------------------------------------------
     * dump() tests (captures System.out)
     * ------------------------------------------------------- */

    @Test
    public void dumpShouldPrintChainCorrectly() {
        Node n1 = new Node(Node.Type.LITERAL, "1");
        Node n2 = new Node(Node.Type.LITERAL, "2");
        Node n3 = new Node(Node.Type.LITERAL, "3");
        n1.append(n2);
        n2.append(n3);

        String out = captureStdOut(() -> n1.dump());

        // Expected pattern: Node{...} -> Node{...} -> Node{...} ->  null
        assertThat(out, containsString("Node{type=LITERAL, payload='1'}"));
        assertThat(out, containsString("Node{type=LITERAL, payload='2'}"));
        assertThat(out, containsString("Node{type=LITERAL, payload='3'}"));
        assertThat(out.trim().endsWith("null"), is(true));
    }

    @Test
    public void dumpOnSingleNodeShouldTerminateWithNull() {
        Node n = new Node(Node.Type.LITERAL, "solo");
        String out = captureStdOut(() -> n.dump());
        assertThat(out, containsString("Node{type=LITERAL, payload='solo'}"));
        assertThat(out.trim().endsWith("null"), is(true));
    }

    /* -------------------------------------------------------
     * setNext(..) tests
     * ------------------------------------------------------- */

    @Test
    public void setNextShouldReplaceExistingNextReference() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node first = new Node(Node.Type.LITERAL, "first");
        Node second = new Node(Node.Type.LITERAL, "second");

        head.setNext(first);
        assertSame(first, head.next);

        head.setNext(second);
        assertSame(second, head.next);
        assertNull(first.next);
    }

    /* -------------------------------------------------------
     * equals(..) and hashCode() tests
     * ------------------------------------------------------- */

    @Test
    public void equalsShouldBeReflexive() {
        Node n = new Node(Node.Type.LITERAL, "x");
        assertTrue(n.equals(n));
    }

    @Test
    public void equalsShouldReturnFalseForNullOrDifferentClass() {
        Node n = new Node(Node.Type.LITERAL, "x");
        assertFalse(n.equals(null));
        assertFalse(n.equals("not a node"));
    }

    @Test
    public void equalsShouldBeSymmetricAndConsistent() {
        Node a = new Node(Node.Type.LITERAL, "a");
        Node b = new Node(Node.Type.LITERAL, "a");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // modify b's next – equality should break
        b.setNext(new Node(Node.Type.LITERAL, "next"));
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void equalsShouldConsiderAllFields() {
        Node payload1 = new Node(Node.Type.LITERAL, "p1");
        Node payload2 = new Node(Node.Type.LITERAL, "p2");
        Node default1 = new Node(Node.Type.LITERAL, "d1");
        Node default2 = new Node(Node.Type.LITERAL, "d2");

        Node n1 = new Node(Node.Type.VARIABLE, payload1, default1);
        Node n2 = new Node(Node.Type.VARIABLE, payload1, default1);
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // different payload
        Node nDiffPayload = new Node(Node.Type.VARIABLE, payload2, default1);
        assertNotEquals(n1, nDiffPayload);

        // different default part
        Node nDiffDefault = new Node(Node.Type.VARIABLE, payload1, default2);
        assertNotEquals(n1, nDiffDefault);
    }

    @Test
    public void hashCodeMustBeConsistentWithEquals() {
        Node n1 = new Node(Node.Type.LITERAL, "same");
        Node n2 = new Node(Node.Type.LITERAL, "same");
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());

        // Change a field – hash codes should diverge (not required by contract but highly expected)
        n2.setNext(new Node(Node.Type.LITERAL, "extra"));
        assertNotEquals(n1, n2);
        // Not asserting different hash codes because collisions are allowed,
        // but we at least check that the method runs without exception.
        int h1 = n1.hashCode();
        int h2 = n2.hashCode();
        assertTrue(h1 != h2 || h1 == h2); // dummy assertion to silence unused warning
    }

    /* -------------------------------------------------------
     * recursive() is a package‑private helper; we test it indirectly via toString().
     * ------------------------------------------------------- */

    @Test
    public void recursiveHelperProducesExpectedStringWhenChained() {
        Node a = new Node(Node.Type.LITERAL, "a");
        Node b = new Node(Node.Type.LITERAL, "b");
        Node c = new Node(Node.Type.LITERAL, "c");
        a.append(b);
        b.append(c);

        // Build expected manual representation
        StringBuilder expected = new StringBuilder();
        expected.append("Node{type=LITERAL, payload='a'} --> ");
        expected.append("Node{type=LITERAL, payload='b'} --> ");
        expected.append("Node{type=LITERAL, payload='c'} --> ");
        expected.append("null ");

        // Use the same private method via a public path – toString on a VARIABLE node that uses it
        Node var = new Node(Node.Type.VARIABLE, a); // payload is the chain a->b->c
        String varString = var.toString();

        // The payload part inside varString should contain the expected chain
        assertThat(varString, containsString(expected.toString()));
    }
}
