package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class Node_hashCode_2_Test {

    /**
     * A mock {@link Node.Type} whose {@code hashCode()} we control.
     */
    @Mock
    Node.Type mockType;

    /**
     * A simple {@link Node} used as the {@code next} reference in some tests.
     */
    Node nextNode;

    /**
     * Helper node used as a reusable {@code next} reference in many tests.
     */
    Node simpleNextNode;

    /**
     * Simple {@link Node.Type} implementation whose {@code hashCode()} can be set
     * explicitly.  This avoids the need to mock a final method.
     */
//     private static final class SimpleNodeType extends Node.Type {

        private final int hash;

//         SimpleNodeType(int hash) {
            this.hash = hash;
        }

//         @Override
//         public int hashCode() {
//             return hash;
//         }

        // equals / toString are not required for the hash‑code tests,
        // but providing a reasonable implementation makes debugging easier.
//         @Override
//         public boolean equals(Object o) {
//             return this == o;
//         }

        @Override
        public String toString() {
            return "SimpleNodeType{" + hash + '}';
        }
    }

    /**
     * Simple object whose {@code hashCode()} throws a configurable exception.
     */
    private static class BadHashObject {

        private final RuntimeException toThrow;

        BadHashObject(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public int hashCode() {
            throw toThrow;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a simple next node that will be reused.
        // It uses the two‑argument constructor (type = null, payload = 3).
        nextNode = new Node(null, Integer.valueOf(3));
    }

    /**
     * Helper that reproduces the hash‑code algorithm used in {@link Node#hashCode()}.
     *
     * @param node the node whose hash code we want to compute manually
     * @return the expected hash code
     */
    private int expectedHashCode(Node node) {
        int result = (node.type != null) ? node.type.hashCode() : 0;
        result = 31 * result + (node.payload != null ? node.payload.hashCode() : 0);
        result = 31 * result + (node.defaultPart != null ? node.defaultPart.hashCode() : 0);
        result = 31 * result + (node.next != null ? expectedHashCode(node.next) : 0);
        return result;
    }

    /**
     * Creates a {@link Node} and forces the given field values via reflection.
     *
     * @param type        the {@code type} field (may be {@code null})
     * @param payload     the {@code payload} field (may be {@code null})
     * @param defaultPart the {@code defaultPart} field (may be {@code null})
     * @param next        the {@code next} field (may be {@code null})
     * @return a fully‑initialised {@link Node}
     */
    private Node createNode(Object type, Object payload, Object defaultPart, Node next) {
        // Use the two‑arg constructor that is known to exist.
        Node node = new Node(null, null);
        try {
            Field fType = Node.class.getDeclaredField("type");
            Field fPayload = Node.class.getDeclaredField("payload");
            Field fDefault = Node.class.getDeclaredField("defaultPart");
            fType.setAccessible(true);
            fPayload.setAccessible(true);
            fDefault.setAccessible(true);
            fType.set(node, type);
            fPayload.set(node, payload);
            fDefault.set(node, defaultPart);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        if (next != null) {
            node.setNext(next);
        }
        return node;
    }

    private static Stream<Arguments> singleNonNullProvider() {
        return Stream.of(// only type non‑null
        Arguments.of("TYPE", null, null, null, "typeOnly"), // only payload non‑null
        Arguments.of(null, 123, null, null, "payloadOnly"), // only defaultPart non‑null
        Arguments.of(null, null, "def", null, "defaultOnly"), // only next non‑null (next node hash = 0)
        Arguments.of(null, null, null, new Node(null, null), "nextOnlyZero"));
    }

    @Test
    @DisplayName("hashCode() returns 0 when all fields are null")
    void hashCode_allFieldsNull() {
        // Node with all fields null (use the 2‑arg constructor with null payload)
        Node node = new Node(null, null);
        // defaultPart stays null; next stays null
        assertEquals(0, node.hashCode(), "Expected hashCode to be 0 when every field is null");
    }

    @Test
    @DisplayName("hashCode() combines non‑null fields correctly")
    void hashCode_allFieldsNonNull() {
        // mock type with hash 5
        Node.Type type = mock(Node.Type.class);
        when(type.hashCode()).thenReturn(5);
        Node node = new Node(type, Integer.valueOf(1), Integer.valueOf(2));
        node.setNext(nextNode);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "hashCode() should combine type, payload, defaultPart and next according to the contract");
    }

    @Test
    @DisplayName("hashCode() changes when a field changes")
    void hashCode_fieldMutationChangesResult() {
        Node.Type type = mock(Node.Type.class);
        when(type.hashCode()).thenReturn(5);
        // first node
        Node node = new Node(type, Integer.valueOf(10));
        node.setNext(nextNode);
        int firstHash = node.hashCode();
        // second node with different payload
        Node node2 = new Node(type, Integer.valueOf(20));
        node2.setNext(nextNode);
        int secondHash = node2.hashCode();
        assertNotEquals(firstHash, secondHash, "Changing the payload should result in a different hash code");
    }

    @Test
    @DisplayName("hashCode() is consistent across multiple invocations")
    void hashCode_consistency() {
        Node.Type type = mock(Node.Type.class);
        when(type.hashCode()).thenReturn(5);
        Node node = new Node(type, Integer.valueOf(7), Integer.valueOf(8));
        node.setNext(nextNode);
        int first = node.hashCode();
        int second = node.hashCode();
        assertEquals(first, second, "hashCode() must be deterministic and return the same value on repeated calls");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("singleNonNullProvider")
    void hashCode_singleNonNullFields(Object typeObj, Object payload, Object defaultPart, Node next, String description) {
        Node.Type type = null;
        if (typeObj != null) {
            type = mock(Node.Type.class);
            when(type.hashCode()).thenReturn(typeObj.toString().hashCode());
        }
        Node node = createNode(type, payload, defaultPart, next);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "Incorrect hashCode when only " + description + " is non‑null");
    }

    @Test
    @DisplayName("hashCode() – all fields non‑null, next hash 0")
    void hashCode_allNonNullNextZero() {
        Node.Type type = mock(Node.Type.class);
        when(type.hashCode()).thenReturn("TYPE".hashCode());
        Node next = new Node(null, null);
        Node node = createNode(type, 123, "def", next);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "All fields non‑null but next hash 0 should match manual calculation");
    }

    @Test
    @DisplayName("hashCode() – non‑null next node with its own hash")
    void hashCode_nonNullNextWithHash() {
        Node.Type type = mock(Node.Type.class);
        when(type.hashCode()).thenReturn("TYPE".hashCode());
        Node.Type nextType = mock(Node.Type.class);
        when(nextType.hashCode()).thenReturn("N".hashCode());
        Node next = createNode(nextType, 1, null, null);
        Node node = createNode(type, 123, "def", next);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "Hash should include recursive contribution of the next node");
    }

    @Test
    @DisplayName("hashCode() – only next non‑null with non‑zero hash")
    void hashCode_onlyNextNonZero() {
        Node.Type nextType = mock(Node.Type.class);
        when(nextType.hashCode()).thenReturn("N".hashCode());
        Node next = createNode(nextType, 1, null, null);
        Node node = createNode(null, null, null, next);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "Only a non‑null next node with its own hash should be reflected");
    }

    @Test
    @DisplayName("hashCode() – colliding hash values (type and payload equal)")
    void hashCode_collidingHashValues() {
        Node.Type type = mock(Node.Type.class);
        when(type.hashCode()).thenReturn(2112);
        Integer payload = Integer.valueOf(2112);
        Node node = createNode(type, payload, null, null);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "When type and payload have identical hash codes, both contributions must be counted");
    }

    @Test
    @DisplayName("hashCode() – negative hash values")
    void hashCode_negativeHashValues() {
        Node.Type type = mock(Node.Type.class);
        when(type.hashCode()).thenReturn("C".hashCode());
        Integer payload = Integer.valueOf(-12345);
        Node node = createNode(type, payload, null, null);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "Negative payload hash must be handled correctly");
    }

    @Test
    @DisplayName("hashCode() – overflow with Integer.MAX_VALUE in defaultPart")
    void hashCode_overflowMaxHash() {
        Object defaultPart = new Object() {

            @Override
            public int hashCode() {
                return Integer.MAX_VALUE;
            }
        };
        Node node = createNode(null, null, defaultPart, null);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "Overflow during multiplication must follow Java's 32‑bit semantics");
    }

    @Test
    @DisplayName("hashCode() – deep next chain (three levels)")
    void hashCode_deepNextChain() {
        // Node C: type=null, payload=5
        Node nodeC = createNode(null, 5, null, null);
        // Node B: type="X", payload=null, next=C
        Node.Type typeX = mock(Node.Type.class);
        when(typeX.hashCode()).thenReturn("X".hashCode());
        Node nodeB = createNode(typeX, null, null, nodeC);
        // Node A: defaultPart="Y", next=B
        Node nodeA = createNode(null, null, "Y", nodeB);
        int expected = expectedHashCode(nodeA);
        assertEquals(expected, nodeA.hashCode(), "Recursive hash accumulation across three linked nodes must match manual calculation");
    }

    @Test
    @DisplayName("hashCode() – mix of non‑null fields (type & defaultPart)")
    void hashCode_mixTypeAndDefaultPart() {
        Node.Type type = mock(Node.Type.class);
        when(type.hashCode()).thenReturn("Z".hashCode());
        Node node = createNode(type, null, "def", null);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "Both type and defaultPart contribute while payload and next are null");
    }

    @Test
    @DisplayName("hashCode() – mix of non‑null fields (payload & defaultPart)")
    void hashCode_mixPayloadAndDefaultPart() {
        Node node = createNode(null, 7, "def", null);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "Payload and defaultPart contribute while type and next are null");
    }

    @Test
    @DisplayName("hashCode() – next node produces a negative hash")
    void hashCode_nextNodeNegativeHash() {
        // payload -2 → hash -2
        Node next = new Node(null, -2);
        Node node = createNode(null, null, null, next);
        int expected = expectedHashCode(node);
        assertEquals(expected, node.hashCode(), "Negative hash from the next node must be added correctly");
    }

    @Test
    @DisplayName("hashCode() – type.hashCode() throws IllegalStateException")
    void hashCode_typeThrowsException() {
        Node.Type badType = mock(Node.Type.class);
        when(badType.hashCode()).thenThrow(new IllegalStateException("type failure"));
        Node node = createNode(badType, null, null, null);
        assertThrows(IllegalStateException.class, node::hashCode, "Exception from type.hashCode() must propagate");
    }

    @Test
    @DisplayName("hashCode() – payload.hashCode() throws RuntimeException")
    void hashCode_payloadThrowsException() {
        BadHashObject badPayload = new BadHashObject(new RuntimeException("payload failure"));
        Node node = createNode(null, badPayload, null, null);
        assertThrows(RuntimeException.class, node::hashCode, "Exception from payload.hashCode() must propagate");
    }

    @Test
    @DisplayName("hashCode() – defaultPart.hashCode() throws IllegalArgumentException")
    void hashCode_defaultPartThrowsException() {
        BadHashObject badDefault = new BadHashObject(new IllegalArgumentException("defaultPart failure"));
        Node node = createNode(null, null, badDefault, null);
        assertThrows(IllegalArgumentException.class, node::hashCode, "Exception from defaultPart.hashCode() must propagate");
    }

    @Test
    @DisplayName("hashCode() – next.hashCode() throws UnsupportedOperationException")
    void hashCode_nextThrowsException() {
        // Create a Node subclass that throws in hashCode()
        Node badNext = new Node(null, null) {

            @Override
            public int hashCode() {
                throw new UnsupportedOperationException("next failure");
            }
        };
        Node node = createNode(null, null, null, badNext);
        assertThrows(UnsupportedOperationException.class, node::hashCode, "Exception from next.hashCode() must propagate");
    }

    @Test
    @DisplayName("hashCode() – cyclic next reference (A→B→A) causes StackOverflowError")
    void hashCode_cyclicReference() {
        Node nodeA = new Node(null, null);
        Node nodeB = new Node(null, null);
        nodeA.setNext(nodeB);
        // creates a cycle
        nodeB.setNext(nodeA);
        assertThrows(StackOverflowError.class, nodeA::hashCode, "A cyclic next chain should result in StackOverflowError");
    }

    @Test
    @DisplayName("hashCode() – self‑referencing node causes StackOverflowError")
    void hashCode_selfReference() {
        Node node = new Node(null, null);
        // self‑reference
        node.setNext(node);
        assertThrows(StackOverflowError.class, node::hashCode, "A node whose next points to itself should cause StackOverflowError");
    }
}