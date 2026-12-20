package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Node_hashCode_Test {

    /**
     * Simple POJO whose {@code hashCode()} returns a predetermined constant.
     */
    private static final class CustomHashObject {

        private final int hash;

        CustomHashObject(int hash) {
            this.hash = hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object o) {
            // Equality is not required for the hashCode tests, but we provide a
            // sensible implementation to avoid surprising behaviour if used elsewhere.
            return (o instanceof CustomHashObject) && ((CustomHashObject) o).hash == this.hash;
        }
    }

    /**
     * Object whose {@code hashCode()} deliberately throws a {@link RuntimeException}.
     * Used to verify that {@link Node#hashCode()} does not swallow the exception.
     */
    private static final class BadHashObject {

        @Override
        public int hashCode() {
            throw new RuntimeException("forced exception from hashCode");
        }
    }

    /**
     * Provides arguments for {@link #hashCode_numericCases}.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>type (int)</li>
     *   <li>value (Object) – may be {@code null}, {@link String},
     *       {@link Integer} or a custom object with a predefined hashCode.</li>
     *   <li>expectedHash (int) – the exact integer the Node should return.</li>
     *   <li>description (String) – used only for readability in the test name.</li>
     * </ul>
     */
    private static Stream<Arguments> hashCodeProvider() {
        return Stream.of(// null value cases
        Arguments.of(0, null, 0, "Node with type LITERAL (0) and null value should produce hashCode 0."), Arguments.of(1, null, 31, "Node with type SIMPLE_KEYWORD (1) and null value should produce hashCode 31."), Arguments.of(2, null, 62, "Node with type COMPOSITE_KEYWORD (2) and null value should produce hashCode 62."), // String "abc" – its hashCode is 96354 in Java
        Arguments.of(0, "abc", 96354, "Node with type 0 and String value \"abc\" should return 96354."), Arguments.of(1, "abc", 96385, "Node with type 1 and String value \"abc\" should return 31*1 + 96354 = 96385."), Arguments.of(2, "abc", 96416, "Node with type 2 and String value \"abc\" should return 31*2 + 96354 = 96416."), // Integer values
        Arguments.of(1, 5, 36, "Node with type 1 and Integer value 5 should return 31*1 + 5 = 36."), // Integer.MAX_VALUE overflow case
        Arguments.of(2, Integer.MAX_VALUE, 61, "Node with type 2 and Integer.MAX_VALUE value – overflow to 61."), // Custom object with hashCode() == 42
        Arguments.of(0, new CustomHashObject(42), 42, "Node with type 0 and custom object hash 42 should produce 42."), Arguments.of(1, new CustomHashObject(42), 73, "Node with type 1 and custom object hash 42 should produce 31*1 + 42 = 73."));
    }

    @Test
    void hashCode_sameTypeAndEqualValue_shouldBeEqual() {
        // given
        Node node1 = new Node(Node.LITERAL, "test");
        Node node2 = new Node(Node.LITERAL, "test");
        // when
        int hash1 = node1.hashCode();
        int hash2 = node2.hashCode();
        // then
        assertEquals(hash1, hash2, "Hash codes must be equal when type and value are identical");
    }

    @Test
    void hashCode_differentType_shouldNotBeEqual() {
        // given
        Node node1 = new Node(Node.LITERAL, "test");
        Node node2 = new Node(Node.SIMPLE_KEYWORD, "test");
        // when
        int hash1 = node1.hashCode();
        int hash2 = node2.hashCode();
        // then
        assertNotEquals(hash1, hash2, "Hash codes should differ when the type differs");
    }

    @Test
    void hashCode_differentValue_shouldNotBeEqual() {
        // given
        Node node1 = new Node(Node.LITERAL, "value1");
        Node node2 = new Node(Node.LITERAL, "value2");
        // when
        int hash1 = node1.hashCode();
        int hash2 = node2.hashCode();
        // then
        assertNotEquals(hash1, hash2, "Hash codes should differ when the value differs");
    }

    @Test
    void hashCode_nullValueHandledCorrectly() {
        // given
        Node nodeWithNull = new Node(Node.COMPOSITE_KEYWORD, null);
        Node nodeWithNonNull = new Node(Node.COMPOSITE_KEYWORD, "nonNull");
        // when
        int hashNull = nodeWithNull.hashCode();
        int hashNonNull = nodeWithNonNull.hashCode();
        // then
        assertNotEquals(hashNull, hashNonNull, "Hash code with null value must differ from hash code with a non‑null value");
        // Also verify that the null case does not throw an exception and follows the contract
        assertEquals(Node.COMPOSITE_KEYWORD, nodeWithNull.getType(), "Node type should be as set by the constructor");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("hashCodeProvider")
    void hashCode_numericCases(int type, Object value, int expectedHash, String description) {
        // given
        Node node = new Node(type, value);
        // when
        int actual = node.hashCode();
        // then
        assertEquals(expectedHash, actual, () -> "Unexpected hashCode. " + description);
    }

    @Test
    void hashCode_multipleInvocations_consistentResult() {
        // given
        Node node = new Node(1, "same");
        // when
        int first = node.hashCode();
        int second = node.hashCode();
        int third = node.hashCode();
        // then
        assertEquals(first, second, "Hash code must be consistent across multiple invocations (first vs second).");
        assertEquals(second, third, "Hash code must be consistent across multiple invocations (second vs third).");
    }

    @Test
    void hashCode_valueHashCodeThrowsRuntimeException_propagatesException() {
        // given
        Node node = new Node(1, new BadHashObject());
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, node::hashCode, "Expected RuntimeException to be propagated from value.hashCode()");
        assertEquals("forced exception from hashCode", thrown.getMessage(), "Exception message should match the one thrown by the value object.");
    }
}
