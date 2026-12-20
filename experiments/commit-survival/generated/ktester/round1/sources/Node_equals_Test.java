package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Node_equals_Test {

    // Common nodes used across several tests
    private Node nodeA;

    private Node nodeB;

    private Node nodeC;

    /**
     * Dummy object with proper {@code equals} based on an {@code id} field.
     */
    private static final class Dummy {

        private final int id;

        Dummy(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof Dummy) && ((Dummy) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * Dummy object whose {@code equals} always returns {@code false}.
     */
    private static final class AlwaysFalseDummy {

        private final int id;

        AlwaysFalseDummy(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    /**
     * Dummy object whose {@code equals} throws a {@link RuntimeException}.
     */
    private static final class ThrowingDummy {

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Intentional exception from ThrowingDummy.equals");
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }

    private static final class ArgumentsHolder {

        final Node node1;

        final Node node2;

        final boolean expected;

        final String description;

        ArgumentsHolder(Node node1, Node node2, boolean expected, String description) {
            this.node1 = node1;
            this.node2 = node2;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Simple nodes with distinct types / values for reuse
        nodeA = new Node(Node.LITERAL, "valueA");
        nodeB = new Node(Node.SIMPLE_KEYWORD, "valueB");
        nodeC = new Node(Node.COMPOSITE_KEYWORD, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        nodeA = null;
        nodeB = null;
        nodeC = null;
    }

    private static Stream<ArgumentsHolder> simpleValueProvider() {
        return Stream.of(// Different type field (LITERAL vs SIMPLE_KEYWORD) -> false
        new ArgumentsHolder(new Node(Node.LITERAL, "value"), new Node(Node.SIMPLE_KEYWORD, "value"), false, "Different type should make nodes unequal even if values match"), // Both values null, same type -> true
        new ArgumentsHolder(new Node(Node.SIMPLE_KEYWORD, null), new Node(Node.SIMPLE_KEYWORD, null), true, "Both values null and same type should be equal"), // One null value, one non‑null -> false
        new ArgumentsHolder(new Node(Node.SIMPLE_KEYWORD, null), new Node(Node.SIMPLE_KEYWORD, "foo"), false, "Null vs non‑null value must be unequal"), // Same non‑null value, same type -> true
        new ArgumentsHolder(new Node(Node.COMPOSITE_KEYWORD, "bar"), new Node(Node.COMPOSITE_KEYWORD, "bar"), true, "Identical non‑null values with same type should be equal"), // Different non‑null values -> false
        new ArgumentsHolder(new Node(Node.COMPOSITE_KEYWORD, "bar"), new Node(Node.COMPOSITE_KEYWORD, "baz"), false, "Different values with same type must be unequal"));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(nodeA.equals(nodeA), "An object must be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        assertFalse(nodeA.equals(null), "Node should not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(nodeA.equals("some string"), "Node should not be equal to an object of another class");
    }

    @Test
    void equals_sameTypeSameValueNoNext_returnsTrue() {
        Node other = new Node(Node.LITERAL, "valueA");
        assertTrue(nodeA.equals(other), "Nodes with same type and equal non‑null value should be equal");
    }

    @Test
    void equals_sameTypeBothValuesNull_returnsTrue() {
        Node n1 = new Node(Node.COMPOSITE_KEYWORD, null);
        Node n2 = new Node(Node.COMPOSITE_KEYWORD, null);
        assertTrue(n1.equals(n2), "Nodes with same type and both values null should be equal");
    }

    @Test
    void equals_sameTypeDifferentValue_returnsFalse() {
        Node other = new Node(Node.LITERAL, "different");
        assertFalse(nodeA.equals(other), "Nodes with same type but different values must not be equal");
    }

    @Test
    void equals_differentTypeSameValue_returnsFalse() {
        Node other = new Node(Node.SIMPLE_KEYWORD, "valueA");
        assertFalse(nodeA.equals(other), "Nodes with different type must not be equal even if values match");
    }

    @Test
    void equals_sameChain_returnsTrue() {
        // Build a chain: nodeA -> nodeB -> nodeC
        nodeA.setNext(nodeB);
        nodeB.setNext(nodeC);
        Node otherA = new Node(Node.LITERAL, "valueA");
        Node otherB = new Node(Node.SIMPLE_KEYWORD, "valueB");
        Node otherC = new Node(Node.COMPOSITE_KEYWORD, null);
        otherA.setNext(otherB);
        otherB.setNext(otherC);
        assertTrue(nodeA.equals(otherA), "Identical node chains must be equal");
    }

    @Test
    void equals_differentNextNode_returnsFalse() {
        // chain length 2
        nodeA.setNext(nodeB);
        Node otherA = new Node(Node.LITERAL, "valueA");
        // otherA has no next node
        assertFalse(nodeA.equals(otherA), "Chains differing in next node must not be equal");
    }

    @Test
    void equals_oneChainLonger_returnsFalse() {
        nodeA.setNext(nodeB);
        // A -> B -> C
        nodeB.setNext(nodeC);
        Node otherA = new Node(Node.LITERAL, "valueA");
        Node otherB = new Node(Node.SIMPLE_KEYWORD, "valueB");
        // A -> B (shorter)
        otherA.setNext(otherB);
        assertFalse(nodeA.equals(otherA), "Chains of different length must not be equal");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("simpleValueProvider")
    void equals_simpleValueScenarios(ArgumentsHolder holder) {
        assertEquals(holder.expected, holder.node1.equals(holder.node2), holder.description);
    }

    @Test
    void equals_arrayDifferentInstances_returnsFalse() {
        int[] arr1 = new int[] { 1, 2 };
        // same contents but different objects
        int[] arr2 = new int[] { 1, 2 };
        Node n1 = new Node(Node.SIMPLE_KEYWORD, arr1);
        Node n2 = new Node(Node.SIMPLE_KEYWORD, arr2);
        assertFalse(n1.equals(n2), "Arrays use reference equality; different instances with same content must be unequal");
    }

    @Test
    void equals_arraySameInstance_returnsTrue() {
        int[] shared = new int[] { 1, 2 };
        Node n1 = new Node(Node.SIMPLE_KEYWORD, shared);
        Node n2 = new Node(Node.SIMPLE_KEYWORD, shared);
        assertTrue(n1.equals(n2), "When both nodes reference the same array instance, equals should return true");
    }

    @Test
    void equals_listSameContentsDifferentInstances_returnsTrue() {
        List<String> list1 = List.of("x", "y");
        // different List objects but equal content
        List<String> list2 = List.of("x", "y");
        Node n1 = new Node(Node.COMPOSITE_KEYWORD, list1);
        Node n2 = new Node(Node.COMPOSITE_KEYWORD, list2);
        assertTrue(n1.equals(n2), "Lists implement equals based on contents; nodes should be equal");
    }

    @Test
    void equals_listSameElementsDifferentOrder_returnsFalse() {
        List<String> list1 = List.of("x", "y");
        // same elements, different order
        List<String> list2 = List.of("y", "x");
        Node n1 = new Node(Node.COMPOSITE_KEYWORD, list1);
        Node n2 = new Node(Node.COMPOSITE_KEYWORD, list2);
        assertFalse(n1.equals(n2), "List order matters; different ordering must make nodes unequal");
    }

    @Test
    void equals_customObjectWithTrueEquality_returnsTrue() {
        Dummy d1 = new Dummy(42);
        Dummy d2 = new Dummy(42);
        Node n1 = new Node(Node.LITERAL, d1);
        Node n2 = new Node(Node.LITERAL, d2);
        assertTrue(n1.equals(n2), "Dummy objects with same id are equal, so nodes should be equal");
    }

    @Test
    void equals_customObjectWithFalseEquality_returnsFalse() {
        AlwaysFalseDummy d1 = new AlwaysFalseDummy(7);
        AlwaysFalseDummy d2 = new AlwaysFalseDummy(7);
        Node n1 = new Node(Node.LITERAL, d1);
        Node n2 = new Node(Node.LITERAL, d2);
        assertFalse(n1.equals(n2), "AlwaysFalseDummy.equals always returns false; nodes must be unequal");
    }

    @Test
    void equals_valueEqualsThrowsRuntimeException_propagates() {
        Node n = new Node(Node.LITERAL, new ThrowingDummy());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> n.equals(new Node(Node.LITERAL, new ThrowingDummy())), "Exception from value.equals should propagate");
        assertEquals("Intentional exception from ThrowingDummy.equals", thrown.getMessage());
    }

    @Test
    void equals_sharedNextInstance_returnsTrue() {
        Node shared = new Node(Node.LITERAL, "y");
        Node left = new Node(Node.SIMPLE_KEYWORD, "x");
        left.setNext(shared);
        Node right = new Node(Node.SIMPLE_KEYWORD, "x");
        // same instance
        right.setNext(shared);
        assertTrue(left.equals(right), "Both nodes reference the exact same next node; recursion should succeed");
    }

    @Test
    void equals_deepChainEquality_returnsTrue() {
        // chainA: a -> b -> c
        Node a1 = new Node(Node.SIMPLE_KEYWORD, "a");
        Node b1 = new Node(Node.SIMPLE_KEYWORD, "b");
        Node c1 = new Node(Node.SIMPLE_KEYWORD, "c");
        a1.setNext(b1);
        b1.setNext(c1);
        // chainB: a -> b -> c (different instances)
        Node a2 = new Node(Node.SIMPLE_KEYWORD, "a");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "b");
        Node c2 = new Node(Node.SIMPLE_KEYWORD, "c");
        a2.setNext(b2);
        b2.setNext(c2);
        assertTrue(a1.equals(a2), "All three levels match in type, value and next, so equals must return true");
    }

    @Test
    void equals_deepChainInequalityAtLeaf_returnsFalse() {
        // chainA: a -> b -> c
        Node a1 = new Node(Node.SIMPLE_KEYWORD, "a");
        Node b1 = new Node(Node.SIMPLE_KEYWORD, "b");
        Node c1 = new Node(Node.SIMPLE_KEYWORD, "c");
        a1.setNext(b1);
        b1.setNext(c1);
        // chainB: a -> b -> z (different leaf value)
        Node a2 = new Node(Node.SIMPLE_KEYWORD, "a");
        Node b2 = new Node(Node.SIMPLE_KEYWORD, "b");
        // different value
        Node c2 = new Node(Node.SIMPLE_KEYWORD, "z");
        a2.setNext(b2);
        b2.setNext(c2);
        assertFalse(a1.equals(a2), "Leaf nodes differ in value, causing the whole equality check to fail");
    }
}