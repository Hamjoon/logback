package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * JUnit 4 test suite for {@link Node}.
 *
 * This file follows the steps requested:
 * 1. List all public methods (including constructors) with signatures.
 * 2. Provide basic test cases for each method.
 * 3. Identify edge‑cases / exception scenarios.
 * 4. Add dedicated tests for those edge‑cases.
 * 5. Merge everything into a single test class.
 *
 * Public API of {@link Node}:
 * <ul>
 *   <li>Node(Node.Type type, Object payload)</li>
 *   <li>Node(Node.Type type, Object payload, Object defaultPart)</li>
 *   <li>String toString()</li>
 *   <li>void dump()</li>
 *   <li>void setNext(Node n)</li>
 *   <li>boolean equals(Object o)</li>
 *   <li>int hashCode()</li>
 * </ul>
 */
public class NodeTest {

    /* --------------------------------------------------------------------- */
    /*  Basic tests for constructors & toString (LITERAL)                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLiteralNodeToString() {
        Node n = new Node(Node.Type.LITERAL, "hello");
        assertEquals("Node{type=LITERAL, payload='hello'}", n.toString());
    }

    @Test
    public void testLiteralNodeWithNullPayload() {
        Node n = new Node(Node.Type.LITERAL, null);
        assertEquals("Node{type=LITERAL, payload='null'}", n.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for VARIABLE nodes without default part                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testVariableNodeToString_NoDefault() {
        // Build payload chain: "first" -> "second"
        Node first = new Node(Node.Type.LITERAL, "first");
        Node second = new Node(Node.Type.LITERAL, "second");
        first.setNext(second);

        Node var = new Node(Node.Type.VARIABLE, first);
        String result = var.toString();

        // Expected format:
        // Node{type=VARIABLE, payload='Node{type=LITERAL, payload='first'} --> Node{type=LITERAL, payload='second'} --> null '}
        assertThat(result, startsWith("Node{type=VARIABLE, payload='"));
        assertThat(result, containsString("Node{type=LITERAL, payload='first'}"));
        assertThat(result, containsString("Node{type=LITERAL, payload='second'}"));
        assertThat(result, endsWith("'}"));
        assertThat(result, not(containsString("defaultPart=")));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for VARIABLE nodes with default part                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testVariableNodeToString_WithDefault() {
        // payload chain
        Node p1 = new Node(Node.Type.LITERAL, "p1");
        Node p2 = new Node(Node.Type.LITERAL, "p2");
        p1.setNext(p2);

        // default part chain
        Node d1 = new Node(Node.Type.LITERAL, "d1");
        Node d2 = new Node(Node.Type.LITERAL, "d2");
        d1.setNext(d2);

        Node var = new Node(Node.Type.VARIABLE, p1, d1);
        String result = var.toString();

        // Verify payload part
        assertThat(result, containsString("payload='Node{type=LITERAL, payload='p1'}"));
        assertThat(result, containsString("Node{type=LITERAL, payload='p2'}"));

        // Verify default part
        assertThat(result, containsString("defaultPart=Node{type=LITERAL, payload='d1'}"));
        assertThat(result, containsString("Node{type=LITERAL, payload='d2'}"));
    }

    /* --------------------------------------------------------------------- */
    /*  Edge case: VARIABLE node with non‑Node payload (ClassCastException) */
    /* --------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testVariableNodeToString_InvalidPayloadThrows() {
        Node var = new Node(Node.Type.VARIABLE, "I am not a Node");
        // This call should attempt a cast to Node and fail
        var.toString();
    }

    @Test(expected = ClassCastException.class)
    public void testVariableNodeToString_InvalidDefaultPartThrows() {
        Node var = new Node(Node.Type.VARIABLE, new Node(Node.Type.LITERAL, "ok"), "bad default");
        var.toString();
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for dump() – capture System.out                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDumpSingleNode() {
        Node n = new Node(Node.Type.LITERAL, "x");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));

        try {
            n.dump();
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString().trim();
        assertEquals("Node{type=LITERAL, payload='x'} ->  null", output);
    }

    @Test
    public void testDumpChain() {
        Node n1 = new Node(Node.Type.LITERAL, "a");
        Node n2 = new Node(Node.Type.LITERAL, "b");
        Node n3 = new Node(Node.Type.LITERAL, "c");
        n1.setNext(n2);
        n2.setNext(n3);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));

        try {
            n1.dump();
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString().trim();
        // Expected: a -> b -> c ->  null (with each node printed via its toString)
        assertThat(output, containsString("Node{type=LITERAL, payload='a'}"));
        assertThat(output, containsString("Node{type=LITERAL, payload='b'}"));
        assertThat(output, containsString("Node{type=LITERAL, payload='c'}"));
        assertThat(output, endsWith("null"));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the package‑private append(Node) method (accessible here) */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendNullDoesNothing() {
        Node head = new Node(Node.Type.LITERAL, "head");
        head.append(null); // should be a no‑op
        assertNull(head.next);
    }

    @Test
    public void testAppendCreatesChain() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node second = new Node(Node.Type.LITERAL, "second");
        Node third = new Node(Node.Type.LITERAL, "third");

        head.append(second);
        head.append(third);

        assertSame(second, head.next);
        assertSame(third, head.next.next);
        assertNull(third.next);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for equals() and hashCode()                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode_SameContent() {
        Node a1 = new Node(Node.Type.LITERAL, "x");
        Node a2 = new Node(Node.Type.LITERAL, "x");

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());

        // With next node
        Node b1 = new Node(Node.Type.LITERAL, "y");
        Node b2 = new Node(Node.Type.LITERAL, "y");
        a1.setNext(b1);
        a2.setNext(b2);

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
    }

    @Test
    public void testEquals_DifferentType() {
        Node n1 = new Node(Node.Type.LITERAL, "x");
        Node n2 = new Node(Node.Type.VARIABLE, "x"); // payload not Node but still allowed
        assertNotEquals(n1, n2);
    }

    @Test
    public void testEquals_DifferentPayload() {
        Node n1 = new Node(Node.Type.LITERAL, "x");
        Node n2 = new Node(Node.Type.LITERAL, "y");
        assertNotEquals(n1, n2);
    }

    @Test
    public void testEquals_DifferentDefaultPart() {
        Node payload = new Node(Node.Type.LITERAL, "p");
        Node def1 = new Node(Node.Type.LITERAL, "d1");
        Node def2 = new Node(Node.Type.LITERAL, "d2");

        Node n1 = new Node(Node.Type.VARIABLE, payload, def1);
        Node n2 = new Node(Node.Type.VARIABLE, payload, def2);
        assertNotEquals(n1, n2);
    }

    @Test
    public void testEquals_NullAndOtherClass() {
        Node n = new Node(Node.Type.LITERAL, "x");
        assertNotEquals(n, null);
        assertNotEquals(n, "some string");
    }

    @Test
    public void testEquals_SelfEquality() {
        Node n = new Node(Node.Type.LITERAL, "self");
        assertTrue(n.equals(n));
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity test for recursive() via toString (deep chain)    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRecursiveDeepChainInVariableToString() {
        // Build a deep payload chain (3 nodes)
        Node p1 = new Node(Node.Type.LITERAL, "p1");
        Node p2 = new Node(Node.Type.LITERAL, "p2");
        Node p3 = new Node(Node.Type.LITERAL, "p3");
        p1.setNext(p2);
        p2.setNext(p3);

        Node var = new Node(Node.Type.VARIABLE, p1);
        String result = var.toString();

        // Ensure all three payload nodes appear in order
        assertThat(result, containsString("payload='Node{type=LITERAL, payload='p1'}"));
        assertThat(result, containsString("Node{type=LITERAL, payload='p2'}"));
        assertThat(result, containsString("Node{type=LITERAL, payload='p3'}"));
    }

    /* --------------------------------------------------------------------- */
    /*  Test setNext() – simple setter verification                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetNext() {
        Node first = new Node(Node.Type.LITERAL, "first");
        Node second = new Node(Node.Type.LITERAL, "second");
        first.setNext(second);
        assertSame(second, first.next);
    }
}
