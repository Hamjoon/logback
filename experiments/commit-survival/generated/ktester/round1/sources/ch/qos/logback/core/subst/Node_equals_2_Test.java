package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Node_equals_2_Test {

    /**
     * Provider for the reflexivity test – creates a few distinct Node instances.
     */
    static Stream<Node> sameReferenceProvider() {
        return Stream.of(new Node(null, "payload"), // assumes an enum constant LITERAL exists
        new Node(null, "payload", "defaultPart"), new Node(Node.Type.LITERAL, "payload"));
    }

    @Test
    void equalsShouldReturnTrueWhenComparingSameInstance() {
        Node node = new Node(null, "payload");
        assertTrue(node.equals(node), "Node must be equal to itself");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsNull() {
        Node node = new Node(null, "payload");
        assertFalse(node.equals(null), "Node must not be equal to null");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsDifferentClass() {
        Node node = new Node(null, "payload");
        String other = "not a node";
        assertFalse(node.equals(other), "Node must not be equal to an object of another class");
    }

    @Test
    void equalsShouldReturnFalseWhenTypesDiffer() {
        // Use two distinct type values that are guaranteed to exist.
        // One node is created with an explicit enum constant, the other with a null type.
        Node nodeA = new Node(Node.Type.LITERAL, "payload");
        Node nodeB = new Node(null, "payload");
        assertFalse(nodeA.equals(nodeB), "Nodes with different types must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenPayloadsDiffer() {
        Node nodeA = new Node(null, "payloadA");
        Node nodeB = new Node(null, "payloadB");
        assertFalse(nodeA.equals(nodeB), "Nodes with different payloads must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenDefaultPartsDiffer() {
        Node nodeA = new Node(null, "payload", "defaultA");
        Node nodeB = new Node(null, "payload", "defaultB");
        assertFalse(nodeA.equals(nodeB), "Nodes with different defaultPart values must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenNextNodesDiffer() {
        Node nextA = new Node(null, "nextPayload");
        Node nextB = new Node(null, "differentNextPayload");
        Node nodeA = new Node(null, "payload");
        Node nodeB = new Node(null, "payload");
        nodeA.setNext(nextA);
        nodeB.setNext(nextB);
        assertFalse(nodeA.equals(nodeB), "Nodes with different next chains must not be equal");
    }

    @Test
    void equalsShouldReturnTrueWhenAllFieldsMatch() {
        Node next = new Node(null, "nextPayload");
        Node nodeA = new Node(null, "payload", "defaultPart");
        Node nodeB = new Node(null, "payload", "defaultPart");
        nodeA.setNext(next);
        // Create a separate but equal instance for the second chain
        nodeB.setNext(new Node(null, "nextPayload"));
        assertTrue(nodeA.equals(nodeB), "Nodes with identical type, payload, defaultPart and next must be equal");
    }
}
