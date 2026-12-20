package ch.qos.logback.core.subst;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Comprehensive JUnit‑4 test suite for {@link Node}.
 * Covers:
 *   - all public constructors
 *   - public methods {@code toString()}, {@code dump()}, {@code setNext()}, {@code equals()}, {@code hashCode()}
 *   - package‑private {@code append()} (tested from same package)
 *   - edge cases such as null arguments, malformed payload/defaultPart and exception scenarios
 */
public class NodeTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @Before
    public void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    /** Restore original System.out after each test */
    @org.junit.After
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. Constructors & basic getters (via reflection of fields)               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void literalNodeConstructorSetsFields() {
        Node n = new Node(Node.Type.LITERAL, "text");
        assertEquals(Node.Type.LITERAL, n.type);
        assertEquals("text", n.payload);
        assertNull(n.defaultPart);
        assertNull(n.next);
    }

    @Test
    public void variableNodeConstructorWithDefaultSetsFields() {
        Node payload = new Node(Node.Type.LITERAL, "payload");
        Node defaultPart = new Node(Node.Type.LITERAL, "default");
        Node n = new Node(Node.Type.VARIABLE, payload, defaultPart);
        assertEquals(Node.Type.VARIABLE, n.type);
        assertEquals(payload, n.payload);
        assertEquals(defaultPart, n.defaultPart);
        assertNull(n.next);
    }

    /* ---------------------------------------------------------------------- */
    /* 2. toString() – normal scenarios                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toStringLiteralNodeShowsPayload() {
        Node n = new Node(Node.Type.LITERAL, "hello");
        String expected = "Node{type=LITERAL, payload='hello'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void toStringLiteralNodeWithNullPayload() {
        Node n = new Node(Node.Type.LITERAL, null);
        String expected = "Node{type=LITERAL, payload='null'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void toStringVariableNodeWithoutDefault() {
        Node payload = new Node(Node.Type.LITERAL, "p");
        Node n = new Node(Node.Type.VARIABLE, payload);
        // payload will be rendered via recursive()
        String expectedPayload = "Node{type=LITERAL, payload='p'} --> null ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "'}";
        assertEquals(expected, n.toString());
    }

    @Test
    public void toStringVariableNodeWithDefault() {
        Node payload = new Node(Node.Type.LITERAL, "p");
        Node def = new Node(Node.Type.LITERAL, "d");
        Node n = new Node(Node.Type.VARIABLE, payload, def);
        String expPayload = "Node{type=LITERAL, payload='p'} --> null ";
        String expDefault = "Node{type=LITERAL, payload='d'} --> null ";
        String expected = "Node{type=VARIABLE, payload='" + expPayload + "', defaultPart=" + expDefault + "}";
        assertEquals(expected, n.toString());
    }

    @Test(expected = ClassCastException.class)
    public void toStringVariableNodeWithNonNodePayloadThrows() {
        Node n = new Node(Node.Type.VARIABLE, "notANode");
        n.toString(); // should attempt cast to Node and fail
    }

    @Test(expected = ClassCastException.class)
    public void toStringVariableNodeWithNonNodeDefaultThrows() {
        Node payload = new Node(Node.Type.LITERAL, "p");
        Node n = new Node(Node.Type.VARIABLE, payload, "notANode");
        n.toString(); // cast of defaultPart to Node fails
    }

    /* ---------------------------------------------------------------------- */
    /* 3. append(Node) – package‑private method                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void appendAddsNodeAtEndOfChain() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node second = new Node(Node.Type.LITERAL, "second");
        Node third = new Node(Node.Type.LITERAL, "third");

        head.append(second);
        head.append(third);

        assertEquals(second, head.next);
        assertEquals(third, head.next.next);
        assertNull(head.next.next.next);
    }

    @Test
    public void appendNullDoesNothing() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node second = new Node(Node.Type.LITERAL, "second");
        head.append(second);
        head.append(null); // should be ignored
        assertEquals(second, head.next);
        assertNull(head.next.next);
    }

    /* ---------------------------------------------------------------------- */
    /* 4. dump() – verify printed representation of a chain                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void dumpPrintsCorrectChainRepresentation() {
        Node n1 = new Node(Node.Type.LITERAL, "1");
        Node n2 = new Node(Node.Type.LITERAL, "2");
        Node n3 = new Node(Node.Type.LITERAL, "3");
        n1.append(n2);
        n1.append(n3);

        n1.dump();

        String output = outContent.toString().trim();
        // Expected pattern (spacing may vary because of System.out.print)
        String expected = "Node{type=LITERAL, payload='1'} -> Node{type=LITERAL, payload='2'} -> Node{type=LITERAL, payload='3'} ->  null";
        assertTrue("Dump output should contain the chain", output.contains(expected));
    }

    @Test
    public void dumpSingleNodeEndsWithNull() {
        Node n = new Node(Node.Type.LITERAL, "solo");
        n.dump();
        String output = outContent.toString().trim();
        assertTrue(output.endsWith("null"));
    }

    /* ---------------------------------------------------------------------- */
    /* 5. setNext(Node) – simple setter                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setNextAssignsNextReference() {
        Node head = new Node(Node.Type.LITERAL, "head");
        Node next = new Node(Node.Type.LITERAL, "next");
        head.setNext(next);
        assertEquals(next, head.next);
    }

    /* ---------------------------------------------------------------------- */
    /* 6. equals(Object) & hashCode() – contract verification                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equalsSameInstanceTrue() {
        Node n = new Node(Node.Type.LITERAL, "same");
        assertTrue(n.equals(n));
    }

    @Test
    public void equalsDifferentTypeFalse() {
        Node n = new Node(Node.Type.LITERAL, "a");
        assertFalse(n.equals("a string"));
    }

    @Test
    public void equalsNullFalse() {
        Node n = new Node(Node.Type.LITERAL, "a");
        assertFalse(n.equals(null));
    }

    @Test
    public void equalsIdenticalStructureTrue() {
        Node n1 = new Node(Node.Type.LITERAL, "x");
        Node n2 = new Node(Node.Type.LITERAL, "x");
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void equalsDifferentPayloadFalse() {
        Node n1 = new Node(Node.Type.LITERAL, "x");
        Node n2 = new Node(Node.Type.LITERAL, "y");
        assertFalse(n1.equals(n2));
    }

    @Test
    public void equalsDifferentDefaultPartFalse() {
        Node p = new Node(Node.Type.LITERAL, "p");
        Node d1 = new Node(Node.Type.LITERAL, "d1");
        Node d2 = new Node(Node.Type.LITERAL, "d2");
        Node n1 = new Node(Node.Type.VARIABLE, p, d1);
        Node n2 = new Node(Node.Type.VARIABLE, p, d2);
        assertFalse(n1.equals(n2));
    }

    @Test
    public void equalsDifferentNextFalse() {
        Node n1 = new Node(Node.Type.LITERAL, "a");
        Node n2 = new Node(Node.Type.LITERAL, "a");
        n1.append(new Node(Node.Type.LITERAL, "next"));
        // n2 has no next
        assertFalse(n1.equals(n2));
    }

    @Test
    public void hashCodeConsistentAcrossCalls() {
        Node n = new Node(Node.Type.LITERAL, "hash");
        int first = n.hashCode();
        int second = n.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void hashCodeChangesWhenStateChanges() {
        Node n = new Node(Node.Type.LITERAL, "a");
        int before = n.hashCode();
        n.append(new Node(Node.Type.LITERAL, "b"));
        int after = n.hashCode();
        assertNotEquals(before, after);
    }

    /* ---------------------------------------------------------------------- */
    /* 7. Recursive helper (indirectly exercised via toString)                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toStringVariableNodeWithChainPayload() {
        // payload chain: p1 -> p2
        Node p1 = new Node(Node.Type.LITERAL, "p1");
        Node p2 = new Node(Node.Type.LITERAL, "p2");
        p1.append(p2);
        Node n = new Node(Node.Type.VARIABLE, p1);
        String expectedPayload = "Node{type=LITERAL, payload='p1'} --> Node{type=LITERAL, payload='p2'} --> null ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "'}";
        assertEquals(expected, n.toString());
    }
}
