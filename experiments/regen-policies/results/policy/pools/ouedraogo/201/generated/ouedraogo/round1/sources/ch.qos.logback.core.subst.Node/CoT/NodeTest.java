package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class NodeTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* ---------------------------------------------------------------------- */

    private Node createLiteralNode(Object payload) {
        return new Node(Node.Type.LITERAL, payload);
    }

    private Node createVariableNode(Object payload, Object defaultPart) {
        return new Node(Node.Type.VARIABLE, payload, defaultPart);
    }

    /* ---------------------------------------------------------------------- */
    /*  1. Constructor basic behaviour                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTwoArgConstructor_initialisesFields() {
        Node n = createLiteralNode("text");
        assertEquals(Node.Type.LITERAL, n.type);
        assertEquals("text", n.payload);
        assertNull(n.defaultPart);
        assertNull(n.next);
    }

    @Test
    public void testThreeArgConstructor_initialisesAllFields() {
        Node payload = createLiteralNode("payload");
        Node defaultPart = createLiteralNode("def");
        Node n = createVariableNode(payload, defaultPart);
        assertEquals(Node.Type.VARIABLE, n.type);
        assertSame(payload, n.payload);
        assertSame(defaultPart, n.defaultPart);
        assertNull(n.next);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. toString() – normal cases                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toString_literalNode() {
        Node n = createLiteralNode("hello");
        String expected = "Node{type=LITERAL, payload='hello'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void toString_variableNode_withoutDefaultPart() {
        Node payload = createLiteralNode("p");
        Node var = createVariableNode(payload, null);
        // payload will be rendered via recursive()
        String expectedStart = "Node{type=VARIABLE, payload='Node{type=LITERAL, payload='p'} --> null '";
        // The exact string built by recursive ends with "null " then the outer '}'
        String actual = var.toString();
        assertTrue(actual.startsWith("Node{type=VARIABLE, payload='Node{type=LITERAL, payload='p'} --> null "));
        assertTrue(actual.endsWith("}"));
        // no defaultPart part should be present
        assertThat(actual, not(containsString("defaultPart=")));
    }

    @Test
    public void toString_variableNode_withDefaultPart() {
        Node payload = createLiteralNode("payload");
        Node defaultPart = createLiteralNode("def");
        Node var = createVariableNode(payload, defaultPart);
        String actual = var.toString();

        // Verify that both payload and defaultPart appear
        assertThat(actual, containsString("type=VARIABLE"));
        assertThat(actual, containsString("payload='Node{type=LITERAL, payload='payload'} --> null "));
        assertThat(actual, containsString(", defaultPart=Node{type=LITERAL, payload='def'} --> null "));
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Edge cases for toString()                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toString_literalNode_withNullPayload() {
        Node n = createLiteralNode(null);
        String expected = "Node{type=LITERAL, payload='null'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void toString_variableNode_withNullPayloadAndDefault() {
        // Both payload and defaultPart are null – allowed because they are Object references
        Node var = createVariableNode(null, null);
        // recursive will be called with null payload -> NullPointerException would be thrown,
        // but the implementation casts payload to Node and passes it; we must avoid NPE.
        // In current implementation payload is assumed non‑null for VARIABLE; this test checks that
        // the method does not crash when payload is null (it will throw ClassCastException).
        try {
            var.toString();
            fail("Expected ClassCastException because payload is null and cast to Node");
        } catch (ClassCastException e) {
            // expected – this is a known limitation; test documents the behaviour.
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  4. append (package‑private) exercised via public API                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void append_nullNode_isNoOp() {
        Node head = createLiteralNode("head");
        // invoke the package‑private method via reflection because it is not public
        try {
            java.lang.reflect.Method m = Node.class.getDeclaredMethod("append", Node.class);
            m.setAccessible(true);
            m.invoke(head, (Object) null);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        assertNull(head.next);
    }

    @Test
    public void append_nodeIsAddedAtEndOfChain() throws Exception {
        Node head = createLiteralNode("head");
        Node middle = createLiteralNode("middle");
        Node tail = createLiteralNode("tail");

        // Build chain head -> middle
        head.append(middle);
        // Append tail; it should become head -> middle -> tail
        head.append(tail);

        // Verify chain via toString of each node
        assertEquals("Node{type=LITERAL, payload='head'}", head.toString());
        assertEquals("Node{type=LITERAL, payload='middle'}", head.next.toString());
        assertEquals("Node{type=LITERAL, payload='tail'}", head.next.next.toString());
        assertNull(head.next.next.next);
    }

    /* ---------------------------------------------------------------------- */
    /*  5. setNext ---------------------------------------------------------------- */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setNext_linksTwoNodes() {
        Node first = createLiteralNode("first");
        Node second = createLiteralNode("second");
        first.setNext(second);
        assertSame(second, first.next);
    }

    /* ---------------------------------------------------------------------- */
    /*  6. equals() – normal and edge cases                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equals_reflexive() {
        Node n = createLiteralNode("x");
        assertTrue(n.equals(n));
    }

    @Test
    public void equals_nullReturnsFalse() {
        Node n = createLiteralNode("x");
        assertFalse(n.equals(null));
    }

    @Test
    public void equals_differentClassReturnsFalse() {
        Node n = createLiteralNode("x");
        assertFalse(n.equals("some string"));
    }

    @Test
    public void equals_differentType() {
        Node a = createLiteralNode("x");
        Node b = createVariableNode(createLiteralNode("x"), null);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_sameStructure() {
        Node payload = createLiteralNode("p");
        Node def = createLiteralNode("d");
        Node n1 = createVariableNode(payload, def);
        Node n2 = createVariableNode(payload, def);
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));
    }

    @Test
    public void equals_differentNextChain() {
        Node head1 = createLiteralNode("h");
        Node head2 = createLiteralNode("h");
        Node next1 = createLiteralNode("n1");
        Node next2 = createLiteralNode("n2");

        head1.setNext(next1);
        head2.setNext(next2);

        assertFalse(head1.equals(head2));
    }

    /* ---------------------------------------------------------------------- */
    /*  7. hashCode – consistency with equals                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void hashCode_consistentWithEquals() {
        Node payload = createLiteralNode("p");
        Node def = createLiteralNode("d");
        Node n1 = createVariableNode(payload, def);
        Node n2 = createVariableNode(payload, def);
        assertEquals(n1, n2);
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  8. dump() – verify printed representation                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void dump_printsChainCorrectly() {
        Node a = createLiteralNode("a");
        Node b = createLiteralNode("b");
        Node c = createLiteralNode("c");
        a.setNext(b);
        b.setNext(c);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos));

        try {
            a.dump();
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString().trim();

        // Expected pattern: each node's toString followed by " -> " and finally "null"
        String expected = a.toString() + " -> " + b.toString() + " -> " + c.toString() + " ->  null";
        assertEquals(expected, output);
    }

    /* ---------------------------------------------------------------------- */
    /*  9. Recursive helper indirectly verified via toString & dump            */
    /* ---------------------------------------------------------------------- */
    // No direct test – covered by the toString and dump tests above.

}
