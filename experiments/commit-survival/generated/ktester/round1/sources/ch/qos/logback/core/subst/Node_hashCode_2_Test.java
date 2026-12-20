package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Node_hashCode_2_Test {

    /**
     * Simple object whose {@code hashCode()} either returns a fixed value
     * or throws a supplied {@link RuntimeException}.
     */
    private static class DummyObject {

        private final Integer hash;

        private final RuntimeException exception;

        DummyObject(int hash) {
            this.hash = hash;
            this.exception = null;
        }

        DummyObject(RuntimeException exception) {
            this.hash = null;
            this.exception = exception;
        }

        @Override
        public int hashCode() {
            if (exception != null) {
                throw exception;
            }
            return hash;
        }
    }

    /**
     * A {@link Node} subclass that returns a predetermined hash code.
     * Used to model a {@code next} node whose internal fields are irrelevant
     * for the test case.
     */
    private static class FixedHashNode extends Node {

        private final int fixedHash;

        FixedHashNode(int fixedHash) {
            super(null, null);
            this.fixedHash = fixedHash;
        }

        @Override
        public int hashCode() {
            return fixedHash;
        }
    }

    /**
     * Simple implementation of {@link Node.Type} that returns a fixed hash code.
     */
//     private static class SimpleType extends Node.Type {

        private final int hash;

        SimpleType(int hash) {
            // Node.Type expects a name; we give a dummy one.
//             super("SimpleType-" + hash);
            this.hash = hash;
        }

//         @Override
//         public int hashCode() {
//             return hash;
//         }
    }

    /**
     * Simple implementation of {@link Node.Type} whose {@code hashCode()}
     * throws an {@link IllegalStateException}.
     */
//     private static class FaultyType extends Node.Type {

        FaultyType() {
//             super("FaultyType");
        }

//         @Override
//         public int hashCode() {
//             throw new IllegalStateException("type failure");
//         }
    }

    /**
     * Utility method that reproduces the exact hash‑code algorithm of {@link Node}.
     */
    private static int computeExpected(Integer typeHash, Integer payloadHash, Integer defaultHash, Integer nextHash) {
        int result = (typeHash != null) ? typeHash : 0;
        result = 31 * result + (payloadHash != null ? payloadHash : 0);
        result = 31 * result + (defaultHash != null ? defaultHash : 0);
        result = 31 * result + (nextHash != null ? nextHash : 0);
        return result;
    }

    private static Stream<Arguments> provideBranchCoverageCases() {
        // Helper to create a Node with the given field hash values.
        // {@code typeHash} is provided via a simple {@link SimpleType}.
        // {@code payloadHash}, {@code defaultHash} are supplied via DummyObject.
        // {@code nextHash} is modelled by FixedHashNode (or null).
        return Stream.of(// 1) all fields null → 0
        Arguments.of(new Node(null, null), 0, "All four fields are null – every branch takes the ‘null’ path."), // 2) only type non‑null (hash 5)
        Arguments.of(nodeWith(typeHash(5), null, null, null), computeExpected(5, null, null, null), "Only `type` is non‑null (hash=5)."), // 3) only payload non‑null (hash 7)
        Arguments.of(nodeWith(null, hashObj(7), null, null), computeExpected(null, 7, null, null), "Only `payload` is non‑null (hash=7)."), // 4) only defaultPart non‑null (hash 11)
        Arguments.of(nodeWith(null, null, hashObj(11), null), computeExpected(null, null, 11, null), "Only `defaultPart` is non‑null (hash=11)."), // 5) only next non‑null (hash 13)
        Arguments.of(nodeWith(null, null, null, new FixedHashNode(13)), computeExpected(null, null, null, 13), "Only `next` is non‑null (hash=13)."), // 6) type & payload non‑null
        Arguments.of(nodeWith(typeHash(5), hashObj(7), null, null), computeExpected(5, 7, null, null), "`type` and `payload` are non‑null, others null."), // 7) type & defaultPart non‑null
        Arguments.of(nodeWith(typeHash(5), null, hashObj(11), null), computeExpected(5, null, 11, null), "`type` and `defaultPart` are non‑null, others null."), // 8) type & next non‑null
        Arguments.of(nodeWith(typeHash(5), null, null, new FixedHashNode(13)), computeExpected(5, null, null, 13), "`type` and `next` are non‑null, others null."), // 9) payload & defaultPart non‑null
        Arguments.of(nodeWith(null, hashObj(7), hashObj(11), null), computeExpected(null, 7, 11, null), "`payload` and `defaultPart` non‑null, others null."), //10) payload & next non‑null
        Arguments.of(nodeWith(null, hashObj(7), null, new FixedHashNode(13)), computeExpected(null, 7, null, 13), "`payload` and `next` non‑null, others null."), //11) defaultPart & next non‑null
        Arguments.of(nodeWith(null, null, hashObj(11), new FixedHashNode(13)), computeExpected(null, null, 11, 13), "`defaultPart` and `next` non‑null, first two fields null."), //12) type, payload, defaultPart non‑null
        Arguments.of(nodeWith(typeHash(5), hashObj(7), hashObj(11), null), computeExpected(5, 7, 11, null), "`type`, `payload`, `defaultPart` non‑null, `next` null."), //13) type, payload, next non‑null
        Arguments.of(nodeWith(typeHash(5), hashObj(7), null, new FixedHashNode(13)), computeExpected(5, 7, null, 13), "`type`, `payload`, `next` non‑null, `defaultPart` null."), //14) type, defaultPart, next non‑null
        Arguments.of(nodeWith(typeHash(5), null, hashObj(11), new FixedHashNode(13)), computeExpected(5, null, 11, 13), "`type`, `defaultPart`, `next` non‑null, `payload` null."), //15) payload, defaultPart, next non‑null
        Arguments.of(nodeWith(null, hashObj(7), hashObj(11), new FixedHashNode(13)), computeExpected(null, 7, 11, 13), "`payload`, `defaultPart`, `next` non‑null, `type` null."), //16) all fields non‑null
        Arguments.of(nodeWith(typeHash(5), hashObj(7), hashObj(11), new FixedHashNode(13)), computeExpected(5, 7, 11, 13), "All fields non‑null – every branch takes the true path."));
    }

    /**
     * Helper to create a mock {@link Node.Type} that returns the supplied hash.
     */
    private static Node.Type typeHash(int hash) {
        return new SimpleType(hash);
    }

    /**
     * Helper to create a {@link DummyObject} with a deterministic hash.
     */
    private static DummyObject hashObj(int hash) {
        return new DummyObject(hash);
    }

    /**
     * Builds a {@link Node} with the given field values.
     *
     * @param type        may be {@code null} or a mocked {@link Node.Type}
     * @param payload     may be {@code null} or an object with a deterministic {@code hashCode()}
     * @param defaultPart may be {@code null} or an object with a deterministic {@code hashCode()}
     * @param next        may be {@code null} or a {@link Node} (often a {@link FixedHashNode})
     * @return a fully‑initialised {@link Node}
     */
    private static Node nodeWith(Node.Type type, Object payload, Object defaultPart, Node next) {
        Node node = new Node(type, payload);
        // package‑private access is allowed
        node.defaultPart = defaultPart;
        node.setNext(next);
        return node;
    }

    /**
     * When every field of the node is {@code null} the hash code must be {@code 0}.
     */
    @Test
    void hashCode_allFieldsNull_returnsZero() {
        Node node = new Node(null, null);
        int expected = 0;
        assertEquals(expected, node.hashCode(), "hashCode should be 0 when type, payload, defaultPart and next are all null");
    }

    /**
     * Verify the calculation when all fields are non‑null.
     * We use simple, deterministic objects (Integer, String) and a mocked {@code Type}
     * whose {@code hashCode()} we control.
     */
    @Test
    void hashCode_allFieldsNonNull_calculatesCorrectly(@Mock Node.Type mockType) {
        // arrange – deterministic hash codes
        Node.Type type = typeHash(42);
        // hashCode = 7
        Integer payload = 7;
        // hashCode = "def".hashCode()
        String defaultPart = "def";
        Node nextNode = new Node(null, null);
        Node node = new Node(type, payload);
        node.defaultPart = defaultPart;
        node.setNext(nextNode);
        int result = type != null ? type.hashCode() : 0;
        result = 31 * result + (payload != null ? payload.hashCode() : 0);
        result = 31 * result + (defaultPart != null ? defaultPart.hashCode() : 0);
        result = 31 * result + (nextNode != null ? nextNode.hashCode() : 0);
        assertEquals(result, node.hashCode(), "hashCode should match the manual calculation when all fields are non‑null");
    }

    /**
     * Verify the calculation when a mixture of null and non‑null fields is present.
     */
    @Test
    void hashCode_mixedNulls_calculatesCorrectly(@Mock Node.Type mockType) {
        Node.Type type = typeHash(13);
        String defaultPart = "xyz";
        Node node = new Node(type, null);
        node.defaultPart = defaultPart;
        int result = type != null ? type.hashCode() : 0;
        // payload null
        result = 31 * result + 0;
        result = 31 * result + (defaultPart != null ? defaultPart.hashCode() : 0);
        // next null
        result = 31 * result + 0;
        assertEquals(result, node.hashCode(), "hashCode should correctly handle a mix of null and non‑null fields");
    }

    /**
     * Parameterised test that checks the hash code for every combination
     * of null / non‑null fields described in the JSON test matrix.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideBranchCoverageCases")
    void hashCode_branchCoverage(Node node, int expected, String description) {
        assertEquals(expected, node.hashCode(), description);
    }

    @Test
    void hashCode_selfReferentialNext_throwsStackOverflowError() {
        Node node = new Node(null, null);
        node.setNext(node);
        assertThrows(StackOverflowError.class, node::hashCode, "Self‑referential `next` should cause StackOverflowError");
    }

    @Test
    void hashCode_extremeHashValues_mixedMaxMin() {
        // type = Integer.MAX_VALUE, payload = Integer.MIN_VALUE, others null
        Node node = nodeWith(typeHash(Integer.MAX_VALUE), hashObj(Integer.MIN_VALUE), null, null);
        int expected = computeExpected(Integer.MAX_VALUE, Integer.MIN_VALUE, null, null);
        assertEquals(expected, node.hashCode(), "Overflow handling with MAX_VALUE and MIN_VALUE");
    }

    @Test
    void hashCode_extremeHashValues_allMax() {
        // all four fields return Integer.MAX_VALUE
        Node node = nodeWith(typeHash(Integer.MAX_VALUE), hashObj(Integer.MAX_VALUE), hashObj(Integer.MAX_VALUE), new FixedHashNode(Integer.MAX_VALUE));
        int expected = computeExpected(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertEquals(expected, node.hashCode(), "Overflow handling when every field contributes Integer.MAX_VALUE");
    }

    @Test
    void hashCode_nestedNextNodeComposition() {
        // next node has only a non‑null payload (hash 7)
        Node inner = nodeWith(null, hashObj(7), null, null);
        Node outer = nodeWith(typeHash(5), null, null, inner);
        int expected = computeExpected(5, null, null, inner.hashCode());
        assertEquals(expected, outer.hashCode(), "Hash code must incorporate recursively computed hash of the next node");
    }

    @Test
    void hashCode_consistencyAcrossInvocations() {
        Node node = nodeWith(typeHash(5), hashObj(7), hashObj(11), null);
        int first = node.hashCode();
        int second = node.hashCode();
        assertEquals(first, second, "hashCode should be deterministic across calls");
    }

    @Test
    void hashCode_indirectCyclicNext_throwsStackOverflowError() {
        Node nodeA = new Node(null, null);
        Node nodeB = new Node(null, null);
        nodeA.setNext(nodeB);
        nodeB.setNext(nodeA);
        assertThrows(StackOverflowError.class, nodeA::hashCode, "Indirect cycle should cause StackOverflowError");
    }

    @Test
    void hashCode_typeHashCodeThrowsIllegalStateException() {
        Node.Type faultyType = new FaultyType();
        Node node = new Node(faultyType, null);
        assertThrows(IllegalStateException.class, node::hashCode, "Exception from type.hashCode() must propagate");
    }

    @Test
    void hashCode_payloadHashCodeThrowsIllegalArgumentException() {
        DummyObject faultyPayload = new DummyObject(new IllegalArgumentException("payload failure"));
        Node node = new Node(null, faultyPayload);
        assertThrows(IllegalArgumentException.class, node::hashCode, "Exception from payload.hashCode() must propagate");
    }

    @Test
    void hashCode_defaultPartHashCodeThrowsRuntimeException() {
        DummyObject faultyDefault = new DummyObject(new RuntimeException("defaultPart failure"));
        Node node = new Node(null, null);
        node.defaultPart = faultyDefault;
        assertThrows(RuntimeException.class, node::hashCode, "Exception from defaultPart.hashCode() must propagate");
    }

    @Test
    void hashCode_nextNodeHashCodeThrowsUnsupportedOperationException() {
        // next node's payload throws the exception
        DummyObject faultyPayload = new DummyObject(new UnsupportedOperationException("payload failure"));
        Node inner = new Node(null, faultyPayload);
        Node outer = new Node(null, null);
        outer.setNext(inner);
        assertThrows(UnsupportedOperationException.class, outer::hashCode, "Exception from next node's hashCode() must propagate");
    }
}