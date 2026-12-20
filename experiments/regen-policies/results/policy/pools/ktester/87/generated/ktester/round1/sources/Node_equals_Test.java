package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class Node_equals_Test {

    private Node nodeA;

    private Node nodeB;

    private Node nodeC;

    @BeforeEach
    void setupBeforeEach() {
        // Simple nodes without a next reference
        nodeA = new Node(Node.LITERAL, "value");
        nodeB = new Node(Node.LITERAL, "value");
        nodeC = new Node(Node.SIMPLE_KEYWORD, "value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        nodeA = null;
        nodeB = null;
        nodeC = null;
    }

    // Helper constructor to set the next reference in one line (used only in tests)
    private Node newNode(int type, Object value, Node next) {
        Node n = new Node(type, value);
        n.setNext(next);
        return n;
    }

    /**
     * ---------- Self Equality ----------
     */
    static Stream<Arguments> selfEqualityProvider() {
        return Stream.of(Arguments.of("same instance", (Function<Node, Node>) (node -> node), true));
    }

    /**
     * ---------- Different Class ----------
     */
    static Stream<Arguments> differentClassProvider() {
        return Stream.of(Arguments.of("Object instance", new Object(), false));
    }

    /**
     * ---------- Different Type ----------
     */
    static Stream<Arguments> differentTypeProvider() {
        Node differentTypeNode = new Node(Node.SIMPLE_KEYWORD, null);
        return Stream.of(Arguments.of("different type, same value (null)", differentTypeNode, false));
    }

    /**
     * ---------- Both Values Null ----------
     */
    static Stream<Arguments> bothValuesNullProvider() {
        Node n1 = new Node(Node.LITERAL, null);
        Node n2 = new Node(Node.LITERAL, null);
        return Stream.of(Arguments.of("both values null, same type", n1, n2, true));
    }

    /**
     * ---------- Both Values Non‑Null and Equal ----------
     */
    static Stream<Arguments> bothValuesNonNullEqualProvider() {
        Node n1 = new Node(Node.COMPOSITE_KEYWORD, "abc");
        Node n2 = new Node(Node.COMPOSITE_KEYWORD, "abc");
        return Stream.of(Arguments.of("same non‑null value and type", n1, n2, true));
    }

    /**
     * ---------- Values Mismatch ----------
     */
    static Stream<Arguments> valuesMismatchProvider() {
        Node n1 = new Node(Node.COMPOSITE_KEYWORD, "abc");
        Node n2 = new Node(Node.COMPOSITE_KEYWORD, "def");
        return Stream.of(Arguments.of("same type, different values", n1, n2, false));
    }

    /**
     * ---------- Next Null vs Non‑Null ----------
     */
//     static Stream<Arguments> nextNullVsNonNullProvider() {
//         Node withNext = newNode(Node.LITERAL, null, new Node(Node.SIMPLE_KEYWORD, "next"));
//         Node withoutNext = new Node(Node.LITERAL, null);
//         return Stream.of(Arguments.of("one next null, the other non‑null", withoutNext, withNext, false));
//     }

    /**
     * ---------- Next Chain Equality (Depth 2) ----------
     */
//     static Stream<Arguments> nextChainEqualityProvider() {
//         Node leafA = new Node(Node.SIMPLE_KEYWORD, "leaf");
//         Node leafB = new Node(Node.SIMPLE_KEYWORD, "leaf");
//         Node headA = newNode(Node.LITERAL, "head", leafA);
//         Node headB = newNode(Node.LITERAL, "head", leafB);
//         return Stream.of(Arguments.of("identical two‑level chain", headA, headB, true));
//     }

    /**
     * ---------- Next Chain Mismatch (Depth 2) ----------
     */
//     static Stream<Arguments> nextChainMismatchProvider() {
//         Node leafA = new Node(Node.SIMPLE_KEYWORD, "leafA");
//         // different value
//         Node leafB = new Node(Node.SIMPLE_KEYWORD, "leafB");
//         Node headA = newNode(Node.LITERAL, "head", leafA);
//         Node headB = newNode(Node.LITERAL, "head", leafB);
//         return Stream.of(Arguments.of("two‑level chain with differing leaf", headA, headB, false));
//     }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(nodeA.equals(nodeA));
    }

    @Test
    void equals_null_returnsFalse() {
        assertFalse(nodeA.equals(null));
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(nodeA.equals("some string"));
    }

    @Test
    void equals_differentType_returnsFalse() {
        // nodeA and nodeC have the same value but different type constants
        assertFalse(nodeA.equals(nodeC));
    }

    @Test
    void equals_differentValue_returnsFalse() {
        Node differentValueNode = new Node(Node.LITERAL, "other");
        assertFalse(nodeA.equals(differentValueNode));
    }

    @Test
    void equals_bothValuesNull_returnsTrue() {
        Node n1 = new Node(Node.LITERAL, null);
        Node n2 = new Node(Node.LITERAL, null);
        assertTrue(n1.equals(n2));
    }

    @Test
    void equals_nextChainEqual_returnsTrue() {
        // Build a chain: nodeA -> nodeB -> nodeC
        Node tail1 = new Node(Node.COMPOSITE_KEYWORD, "tail");
        Node middle1 = newNode(Node.SIMPLE_KEYWORD, "mid", tail1);
        Node head1 = newNode(Node.LITERAL, "head", middle1);
        Node tail2 = new Node(Node.COMPOSITE_KEYWORD, "tail");
        Node middle2 = newNode(Node.SIMPLE_KEYWORD, "mid", tail2);
        Node head2 = newNode(Node.LITERAL, "head", middle2);
        assertTrue(head1.equals(head2));
    }

    @Test
    void equals_nextChainDifferent_returnsFalse() {
        // Chain 1
        Node tail1 = new Node(Node.COMPOSITE_KEYWORD, "tail");
        Node middle1 = newNode(Node.SIMPLE_KEYWORD, "mid", tail1);
        Node head1 = newNode(Node.LITERAL, "head", middle1);
        // Chain 2 – different tail value
        Node tail2 = new Node(Node.COMPOSITE_KEYWORD, "differentTail");
        Node middle2 = newNode(Node.SIMPLE_KEYWORD, "mid", tail2);
        Node head2 = newNode(Node.LITERAL, "head", middle2);
        assertFalse(head1.equals(head2));
    }

    @ParameterizedTest(name = "[{index}] Self Equality – {0}")
    @MethodSource("selfEqualityProvider")
    void equals_selfEquality(String description, java.util.function.Function<Node, Node> nodeSupplier, boolean expected) {
        // nodeA is the instance under test
        Node subject = nodeA;
        Node other = nodeSupplier.apply(subject);
        assertEquals(expected, subject.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] Different Class – {0}")
    @MethodSource("differentClassProvider")
    void equals_differentClass(String description, Object other, boolean expected) {
        assertEquals(expected, nodeA.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] Different Type – {0}")
    @MethodSource("differentTypeProvider")
    void equals_differentType(String description, Node other, boolean expected) {
        assertEquals(expected, nodeA.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] Both Values Null – {0}")
    @MethodSource("bothValuesNullProvider")
    void equals_bothValuesNull(String description, Node left, Node right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
    }

    @ParameterizedTest(name = "[{index}] Both Values Non‑Null Equal – {0}")
    @MethodSource("bothValuesNonNullEqualProvider")
    void equals_bothValuesNonNullEqual(String description, Node left, Node right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
    }

    @ParameterizedTest(name = "[{index}] Values Mismatch – {0}")
    @MethodSource("valuesMismatchProvider")
    void equals_valuesMismatch(String description, Node left, Node right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
    }

    @ParameterizedTest(name = "[{index}] Next Null vs Non‑Null – {0}")
    @MethodSource("nextNullVsNonNullProvider")
    void equals_nextNullVsNonNull(String description, Node left, Node right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
    }

    @ParameterizedTest(name = "[{index}] Next Chain Equality – {0}")
    @MethodSource("nextChainEqualityProvider")
    void equals_nextChainEquality(String description, Node left, Node right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
    }

    @ParameterizedTest(name = "[{index}] Next Chain Mismatch – {0}")
    @MethodSource("nextChainMismatchProvider")
    void equals_nextChainMismatch(String description, Node left, Node right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
    }
}