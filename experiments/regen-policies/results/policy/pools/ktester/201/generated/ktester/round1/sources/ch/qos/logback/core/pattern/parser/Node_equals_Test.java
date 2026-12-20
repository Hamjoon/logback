package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Node_equals_Test {

    /**
     * Reusable Node instances for the tests
     */
    private Node literalNode;

    private Node keywordNode;

    private Node compositeNode;

    /**
     * A value object whose {@code equals} deliberately throws an
     * {@link IllegalStateException}.  Used to verify that Node.equals
     * propagates exceptions from the value's equals implementation.
     */
    private static final class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new IllegalStateException("Bad equals invoked");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Simple nodes without a next reference.
        literalNode = new Node(Node.LITERAL, "literal");
        keywordNode = new Node(Node.SIMPLE_KEYWORD, "keyword");
        compositeNode = new Node(Node.COMPOSITE_KEYWORD, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary).
        literalNode = null;
        keywordNode = null;
        compositeNode = null;
    }

    /**
     * Supplies a stream of arguments representing the JSON matrix for
     * normal (non‑exceptional) equality checks.
     */
    private static Stream<Arguments> equalityMatrixProvider() {
        return Stream.of(// identity check – already covered but kept for completeness
        Arguments.of(new Node(Node.LITERAL, "alpha"), new Node(Node.LITERAL, "alpha"), /*same instance will be used in test*/
        true, "same instance (identity)"), // null comparison – already covered
        Arguments.of(new Node(Node.SIMPLE_KEYWORD, null), null, false, "node vs null"), // different class
        Arguments.of(new Node(Node.COMPOSITE_KEYWORD, "kw"), "just a string", false, "node vs unrelated class"), // different type, same value
        Arguments.of(new Node(Node.LITERAL, "v1"), new Node(Node.SIMPLE_KEYWORD, "v1"), false, "different type, same value"), // both values null
        Arguments.of(new Node(Node.SIMPLE_KEYWORD, null), new Node(Node.SIMPLE_KEYWORD, null), true, "both values null"), // one value null, other non‑null
        Arguments.of(new Node(Node.SIMPLE_KEYWORD, null), new Node(Node.SIMPLE_KEYWORD, "nonNull"), false, "one value null, other non‑null"), // same type & non‑null value
        Arguments.of(new Node(Node.LITERAL, "same"), new Node(Node.LITERAL, "same"), true, "same type & equal non‑null values"), // same type, different values
        Arguments.of(new Node(Node.LITERAL, "first"), new Node(Node.LITERAL, "second"), false, "same type, different values"), // equal next chain (depth 2)
        Arguments.of(nodeWithNext(Node.COMPOSITE_KEYWORD, "kw", Node.LITERAL, "inner", null), nodeWithNext(Node.COMPOSITE_KEYWORD, "kw", Node.LITERAL, "inner", null), true, "equal two‑node chain"), // different next node value
        Arguments.of(nodeWithNext(Node.COMPOSITE_KEYWORD, "kw", Node.LITERAL, "inner1", null), nodeWithNext(Node.COMPOSITE_KEYWORD, "kw", Node.LITERAL, "inner2", null), false, "different next node value"), // three‑node chain equal
        Arguments.of(nodeChain(new int[] { Node.SIMPLE_KEYWORD, Node.LITERAL, Node.COMPOSITE_KEYWORD }, new String[] { "head", "mid", null }, new Object[] { null, null, null }), nodeChain(new int[] { Node.SIMPLE_KEYWORD, Node.LITERAL, Node.COMPOSITE_KEYWORD }, new String[] { "head", "mid", null }, new Object[] { null, null, null }), true, "three‑node chain equal"), // chain length mismatch
        Arguments.of(nodeChain(new int[] { Node.SIMPLE_KEYWORD, Node.LITERAL, Node.COMPOSITE_KEYWORD }, new String[] { "head", "mid", "tail" }, new Object[] { null, null, null }), nodeChain(new int[] { Node.SIMPLE_KEYWORD, Node.LITERAL }, new String[] { "head", "mid" }, new Object[] { null, null }), false, "different chain lengths"));
    }

    /**
     * Helper to create a node with a single next reference.
     */
    private static Node nodeWithNext(int type, Object value, int nextType, Object nextValue, Node nextNext) {
        Node n = new Node(type, value);
        Node next = new Node(nextType, nextValue);
        n.setNext(next);
        if (nextNext != null) {
            next.setNext(nextNext);
        }
        return n;
    }

    /**
     * Helper to build a chain of nodes from parallel arrays.
     */
    private static Node nodeChain(int[] types, String[] values, Object[] extra) {
        if (types.length == 0) {
            return null;
        }
        Node head = new Node(types[0], values[0]);
        Node current = head;
        for (int i = 1; i < types.length; i++) {
            Node nxt = new Node(types[i], values[i]);
            current.setNext(nxt);
            current = nxt;
        }
        return head;
    }

    @Test
    @DisplayName("equals returns true for the same instance")
    void testEqualsSameReference() {
        assertTrue(literalNode.equals(literalNode));
    }

    @Test
    @DisplayName("equals returns false when compared with null")
    void testEqualsNull() {
        assertFalse(literalNode.equals(null));
    }

    @Test
    @DisplayName("equals returns false when compared with an unrelated type")
    void testEqualsDifferentClass() {
        assertFalse(literalNode.equals("some string"));
    }

    @Test
    @DisplayName("equals returns false for nodes with different type")
    void testEqualsDifferentType() {
        Node other = new Node(Node.SIMPLE_KEYWORD, "literal");
        assertFalse(literalNode.equals(other));
    }

    @Test
    @DisplayName("equals returns false when values differ")
    void testEqualsDifferentValue() {
        Node other = new Node(Node.LITERAL, "different");
        assertFalse(literalNode.equals(other));
    }

    @Test
    @DisplayName("equals returns true when type and value are equal and next is null")
    void testEqualsSameTypeSameValueNoNext() {
        Node other = new Node(Node.LITERAL, "literal");
        assertTrue(literalNode.equals(other));
    }

    @Test
    @DisplayName("equals handles null values correctly")
    void testEqualsBothValuesNull() {
        Node n1 = new Node(Node.LITERAL, null);
        Node n2 = new Node(Node.LITERAL, null);
        assertTrue(n1.equals(n2));
    }

    @Test
    @DisplayName("equals returns false when one value is null and the other is not")
    void testEqualsOneValueNull() {
        Node n1 = new Node(Node.LITERAL, null);
        Node n2 = new Node(Node.LITERAL, "not null");
        assertFalse(n1.equals(n2));
    }

    @Test
    @DisplayName("equals returns true when both next references are equal")
    void testEqualsNextChainEqual() {
        Node n1 = new Node(Node.LITERAL, "head");
        Node n1Next = new Node(Node.SIMPLE_KEYWORD, "next");
        n1.setNext(n1Next);
        Node n2 = new Node(Node.LITERAL, "head");
        Node n2Next = new Node(Node.SIMPLE_KEYWORD, "next");
        n2.setNext(n2Next);
        assertTrue(n1.equals(n2));
    }

    @Test
    @DisplayName("equals returns false when next chains differ in value")
    void testEqualsNextChainDifferentValue() {
        Node n1 = new Node(Node.LITERAL, "head");
        Node n1Next = new Node(Node.SIMPLE_KEYWORD, "next1");
        n1.setNext(n1Next);
        Node n2 = new Node(Node.LITERAL, "head");
        Node n2Next = new Node(Node.SIMPLE_KEYWORD, "next2");
        n2.setNext(n2Next);
        assertFalse(n1.equals(n2));
    }

    @Test
    @DisplayName("equals returns false when one node has a next and the other does not")
    void testEqualsOneHasNextOtherDoesNot() {
        Node n1 = new Node(Node.LITERAL, "head");
        Node n1Next = new Node(Node.SIMPLE_KEYWORD, "next");
        n1.setNext(n1Next);
        // next is null
        Node n2 = new Node(Node.LITERAL, "head");
        assertFalse(n1.equals(n2));
    }

    @Test
    @DisplayName("equals works for a longer chain of nodes")
    void testEqualsLongChain() {
        // Build chain A: A1 -> A2 -> A3
        Node a1 = new Node(Node.LITERAL, "a1");
        Node a2 = new Node(Node.SIMPLE_KEYWORD, "a2");
        Node a3 = new Node(Node.COMPOSITE_KEYWORD, null);
        a1.setNext(a2);
        a2.setNext(a3);
        // Build chain B with identical content
        Node b1 = new Node(Node.LITERAL, "a1");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "a2");
        Node b3 = new Node(Node.COMPOSITE_KEYWORD, null);
        b1.setNext(b2);
        b2.setNext(b3);
        assertTrue(a1.equals(b1));
    }

    @Test
    @DisplayName("equals returns false when long chains differ at the last node")
    void testEqualsLongChainDifferentLastNode() {
        // Chain A: A1 -> A2 -> A3
        Node a1 = new Node(Node.LITERAL, "a1");
        Node a2 = new Node(Node.SIMPLE_KEYWORD, "a2");
        Node a3 = new Node(Node.COMPOSITE_KEYWORD, null);
        a1.setNext(a2);
        a2.setNext(a3);
        // Chain B: B1 -> B2 -> B3 (different value in last node)
        Node b1 = new Node(Node.LITERAL, "a1");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "a2");
        Node b3 = new Node(Node.COMPOSITE_KEYWORD, "different");
        b1.setNext(b2);
        b2.setNext(b3);
        assertFalse(a1.equals(b1));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("equalityMatrixProvider")
    @DisplayName("parameterized equality matrix")
    void testEqualityMatrix(Node node, Object otherObj, boolean expected, String description) {
        // For the identity case we need the exact same instance
        if (description.equals("same instance (identity)")) {
            // keep reference
            node = node;
            otherObj = node;
        }
        boolean result = node.equals(otherObj);
        assertEquals(expected, result, description);
    }

    @Test
    @DisplayName("equals throws StackOverflowError on self‑referencing cycles")
    // guard against endless recursion
    @Timeout(2)
    void testEqualsSelfReferencingCycle() {
        // Create two nodes that reference themselves, forming a cycle.
        Node nodeA = new Node(Node.LITERAL, "a");
        // self‑reference
        nodeA.setNext(nodeA);
        Node nodeB = new Node(Node.LITERAL, "a");
        // self‑reference
        nodeB.setNext(nodeB);
        // The recursive implementation does not detect cycles, so a
        // StackOverflowError is expected.
        assertThrows(StackOverflowError.class, () -> nodeA.equals(nodeB));
    }

    @Test
    @DisplayName("equals propagates exception thrown by value.equals")
    void testEqualsValueThrowsException() {
        BadEquals bad = new BadEquals();
        Node node1 = new Node(Node.SIMPLE_KEYWORD, bad);
        Node node2 = new Node(Node.SIMPLE_KEYWORD, bad);
        Executable exec = () -> node1.equals(node2);
        IllegalStateException ex = assertThrows(IllegalStateException.class, exec);
        assertEquals("Bad equals invoked", ex.getMessage());
    }
}