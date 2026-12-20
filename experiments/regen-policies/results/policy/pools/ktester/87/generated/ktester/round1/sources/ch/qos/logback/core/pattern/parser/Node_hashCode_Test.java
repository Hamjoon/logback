package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Node_hashCode_Test {

    /**
     * Returns a constant hash code of 42.
     */
    private static final class Hash42 {

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /**
     * Returns a constant hash code of -5.
     */
    private static final class HashMinus5 {

        @Override
        public int hashCode() {
            return -5;
        }
    }

    /**
     * Throws IllegalStateException from hashCode().
     */
    private static final class ThrowsIllegalState {

        @Override
        public int hashCode() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Throws NullPointerException from hashCode().
     */
    private static final class ThrowsNPE {

        @Override
        public int hashCode() {
            throw new NullPointerException("null");
        }
    }

    /**
     * Throws AssertionError from hashCode().
     */
    private static final class ThrowsAssertionError {

        @Override
        public int hashCode() {
            throw new AssertionError("assert");
        }
    }

    // ---------- Normal hashCode calculations ----------
    private static Stream<Arguments> normalHashCodeCases() {
        return Stream.of(// group: Node.hashCode
        Arguments.of(Node.LITERAL, null, 0, "Node with type LITERAL (0) and a null value."), Arguments.of(Node.SIMPLE_KEYWORD, null, 31, "Node with type SIMPLE_KEYWORD (1) and a null value."), Arguments.of(Node.COMPOSITE_KEYWORD, "test", 31 * Node.COMPOSITE_KEYWORD + "test".hashCode(), "Node with type COMPOSITE_KEYWORD (2) and a non‑null String value \"test\"."), Arguments.of(5, new Hash42(), 31 * 5 + 42, "Node with arbitrary type 5 and a custom object whose hashCode() returns 42."), // group: Node.hashCode_additional_cases
        Arguments.of(Integer.MAX_VALUE, null, // overflow is intentional
        31 * Integer.MAX_VALUE, "Node with type Integer.MAX_VALUE and a null value (overflow test)."), Arguments.of(-1, null, 31 * -1, "Node with a negative type (-1) and a null value."), Arguments.of(Node.LITERAL, "", 31 * Node.LITERAL + "".hashCode(), "Node with type LITERAL (0) and a non‑null empty String value \"\"."), Arguments.of(Node.LITERAL, Integer.valueOf(123), 31 * Node.LITERAL + 123, "Node with type LITERAL (0) and a non‑null Integer value 123."), Arguments.of(Node.COMPOSITE_KEYWORD, new HashMinus5(), 31 * Node.COMPOSITE_KEYWORD + (-5), "Node with type COMPOSITE_KEYWORD (2) and a custom object whose hashCode() returns -5."), Arguments.of(4, Boolean.TRUE, 31 * 4 + Boolean.TRUE.hashCode(), "Node with type 4 and a Boolean true value."));
    }

    // ---------- Cases where two nodes must yield the same hashCode ----------
    private static Stream<Arguments> sameHashCodeCases() {
        return Stream.of(// group: Node.hashCode (same)
        Arguments.of(3, // first instance
        new StringBuilder("abc").toString(), // second instance, equal content
        new StringBuilder("abc").toString(), "Two Nodes having identical type (3) and equal String values \"abc\"."), // group: Node.hashCode_additional_cases (same)
        Arguments.of(6, new StringBuilder("xyz").toString(), new StringBuilder("xyz").toString(), "Two Nodes with identical type (6) and equal String values \"xyz\"."));
    }

    // ---------- Exception propagation ----------
    private static Stream<Arguments> exceptionHashCodeCases() {
        return Stream.of(Arguments.of(new ThrowsIllegalState(), IllegalStateException.class, "Node with a value whose hashCode() throws IllegalStateException."), Arguments.of(new ThrowsNPE(), NullPointerException.class, "Node with a value whose hashCode() throws NullPointerException."), Arguments.of(new ThrowsAssertionError(), AssertionError.class, "Node with a value whose hashCode() throws AssertionError."));
    }

    @Test
    void hashCode_isConsistentForSameInstance() {
        Node node = new Node(Node.LITERAL, "sample");
        int first = node.hashCode();
        int second = node.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple calls on the same instance");
    }

    @Test
    void hashCode_isEqualForEqualNodes() {
        Node node1 = new Node(Node.SIMPLE_KEYWORD, "value");
        Node node2 = new Node(Node.SIMPLE_KEYWORD, "value");
        // Assuming equals is correctly implemented, equal objects must have equal hash codes
        assertEquals(node1, node2, "Nodes with same type and value should be equal");
        assertEquals(node1.hashCode(), node2.hashCode(), "Equal nodes must return the same hashCode");
    }

    @Test
    void hashCode_differsWhenTypeDiffers() {
        Node nodeWithLiteral = new Node(Node.LITERAL, "same");
        Node nodeWithKeyword = new Node(Node.SIMPLE_KEYWORD, "same");
        assertNotEquals(nodeWithLiteral, nodeWithKeyword, "Nodes with different types should not be equal");
        assertNotEquals(nodeWithLiteral.hashCode(), nodeWithKeyword.hashCode(), "Different types should lead to different hashCodes");
    }

    @Test
    void hashCode_handlesNullValueCorrectly() {
        // Node constructed with only type => value is null
        Node node = new Node(Node.COMPOSITE_KEYWORD);
        // value == null contributes 0
        int expected = (31 * Node.COMPOSITE_KEYWORD) + 0;
        assertEquals(expected, node.hashCode(), "hashCode should correctly handle a null value");
    }

    @Test
    void hashCode_differsWhenValueDiffers() {
        Node nodeA = new Node(Node.LITERAL, "A");
        Node nodeB = new Node(Node.LITERAL, "B");
        assertNotEquals(nodeA, nodeB, "Nodes with different values should not be equal");
        assertNotEquals(nodeA.hashCode(), nodeB.hashCode(), "Different values should lead to different hashCodes");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("normalHashCodeCases")
    void hashCode_calculatesExpectedValue(int type, Object value, int expected, String description) {
        Node node = (value == null) ? new Node(type) : new Node(type, value);
        assertEquals(expected, node.hashCode(), () -> "Unexpected hashCode for case: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("sameHashCodeCases")
    void hashCode_sameResultForEqualNodes(int type, Object value1, Object value2, String description) {
        Node n1 = new Node(type, value1);
        Node n2 = new Node(type, value2);
        assertEquals(n1, n2, "Nodes should be equal according to equals()");
        assertEquals(n1.hashCode(), n2.hashCode(), () -> "Hash codes should be identical for equal nodes: " + description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("exceptionHashCodeCases")
    void hashCode_propagatesRuntimeExceptions(Object badValue, Class<? extends Throwable> expectedException, String description) {
        Node node = new Node(Node.LITERAL, badValue);
        Throwable thrown = assertThrows(expectedException, node::hashCode, () -> "Expected exception not thrown for case: " + description);
        // Optional: verify the exception message matches the one we threw
        assertNotNull(thrown.getMessage());
    }
}