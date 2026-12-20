package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// No Mockito usage now, but kept from template
@ExtendWith(MockitoExtension.class)
class Node_hashCode_Test {

    /**
     * Simple dummy class whose {@code hashCode()} returns a pre‑determined value.
     * Used to verify that {@link Node#hashCode()} correctly incorporates the hash of
     * arbitrary objects.
     */
    private static final class Dummy {

        private final int hash;

        Dummy(int hash) {
            this.hash = hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public String toString() {
            return "Dummy(" + hash + ")";
        }
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * <p>Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code type} integer</li>
     *   <li>the {@code value} object (may be {@code null}, a {@link String},
     *       an {@link Integer}, a {@link Long} or a custom {@link Dummy} instance)</li>
     *   <li>the expected hash code as calculated by the Node implementation</li>
     * </ul>
     */
    static Stream<Arguments> hashCodeProvider() {
        return Stream.of(// type = LITERAL (0) and value is null → hashCode = 0
        Arguments.of(Node.LITERAL, null, 0), // type = SIMPLE_KEYWORD (1) and value is null → hashCode = 31 * 1 + 0 = 31
        Arguments.of(Node.SIMPLE_KEYWORD, null, 31), // type = COMPOSITE_KEYWORD (2) and value is null → hashCode = 31 * 2 + 0 = 62
        Arguments.of(Node.COMPOSITE_KEYWORD, null, 62), // non‑standard type (5) with a non‑null String value ("test")
        // String "test".hashCode() = 3_556_498 → 31*5 + 3_556_498 = 3_556_653
        Arguments.of(5, "test", 3_556_653), // type = 0 and value is a custom object whose hashCode() returns 42
        Arguments.of(0, new Dummy(42), 42), // type = 1 and value is a custom object whose hashCode() returns 0
        Arguments.of(1, new Dummy(0), 31), // type = Integer.MAX_VALUE and value is null → overflow case
        // (31 * Integer.MAX_VALUE) = 2_147_483_617 (int overflow wraps)
        Arguments.of(Integer.MAX_VALUE, null, 2_147_483_617), // type = 0 and value is an Integer object with value Integer.MAX_VALUE
        // Integer.hashCode() returns the int itself
        Arguments.of(0, Integer.valueOf(Integer.MAX_VALUE), Integer.MAX_VALUE), // type = 0 and value is a Long object with value 0L
        // Long.hashCode() for 0L is 0
        Arguments.of(0, Long.valueOf(0L), 0));
    }

    @Test
    @DisplayName("hashCode returns same value for equal Nodes (same type & non‑null value)")
    void hashCode_sameTypeAndValue_areEqual() {
        // given
        Node node1 = new Node(Node.LITERAL, "sample");
        Node node2 = new Node(Node.LITERAL, "sample");
        // when
        int hash1 = node1.hashCode();
        int hash2 = node2.hashCode();
        // then
        assertEquals(hash1, hash2, "Hash codes should be equal for Nodes with same type and value");
    }

    @Test
    @DisplayName("hashCode differs when type differs")
    void hashCode_differentType_areNotEqual() {
        // given
        Node node1 = new Node(Node.LITERAL, "sample");
        Node node2 = new Node(Node.SIMPLE_KEYWORD, "sample");
        // when
        int hash1 = node1.hashCode();
        int hash2 = node2.hashCode();
        // then
        assertNotEquals(hash1, hash2, "Hash codes should differ when node types differ");
    }

    @Test
    @DisplayName("hashCode handles null value correctly")
    void hashCode_nullValue_computedProperly() {
        // given
        Node nodeWithNull = new Node(Node.COMPOSITE_KEYWORD, null);
        Node nodeWithNonNull = new Node(Node.COMPOSITE_KEYWORD, "notNull");
        // when
        int hashNull = nodeWithNull.hashCode();
        int hashNonNull = nodeWithNonNull.hashCode();
        // then
        // The hash for the null value case should be based only on the type
        // 31*type + 0 => 31*type
        int expectedNullHash = Node.COMPOSITE_KEYWORD;
        // replicating the algorithm
        int computed = 31 * Node.COMPOSITE_KEYWORD;
        assertEquals(computed, hashNull, "Hash code for null value should follow the algorithm");
        assertNotEquals(hashNull, hashNonNull, "Hash codes should differ when one value is null and the other is not");
    }

    @Test
    @DisplayName("hashCode is consistent across multiple invocations")
    void hashCode_consistency_multipleCalls() {
        // given
        Node node = new Node(Node.SIMPLE_KEYWORD, "consistent");
        // when
        int first = node.hashCode();
        int second = node.hashCode();
        int third = node.hashCode();
        // then
        assertEquals(first, second, "Hash code should be consistent across calls");
        assertEquals(second, third, "Hash code should be consistent across calls");
    }

    /**
     * Parameterized test that validates the exact hash code computation for a variety of
     * {@code type} and {@code value} combinations, including nulls, primitive wrappers,
     * strings and custom objects with a deterministic {@code hashCode()}.
     */
    @ParameterizedTest(name = "[{index}] type={0}, value={1} => expected={2}")
    @MethodSource("hashCodeProvider")
    @DisplayName("hashCode matches expected value for supplied type/value pairs")
    void testHashCode(int type, Object value, int expected) {
        // given
        Node node = new Node(type, value);
        // when
        int actual = node.hashCode();
        // then
        assertEquals(expected, actual, () -> String.format("Unexpected hashCode for type=%d, value=%s", type, value));
    }
}