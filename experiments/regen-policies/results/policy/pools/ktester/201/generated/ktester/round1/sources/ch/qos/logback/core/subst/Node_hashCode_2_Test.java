package ch.qos.logback.core.subst;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Node_hashCode_2_Test {

    class BadPayload {

        @Override
        public int hashCode() {
            throw new IllegalStateException("payload hashCode failure");
        }
    }

//     class BadPayload {

        @Override
        public int hashCode() {
            throw new IllegalStateException("payload hashCode failure");
        }
    }

    // ---------------------------------------------------------------------
    private int expectedHash(Node.Type type, Object payload, Object defaultPart, Node next) {
        int result = (type != null) ? type.hashCode() : 0;
        result = 31 * result + (payload != null ? payload.hashCode() : 0);
        result = 31 * result + (defaultPart != null ? defaultPart.hashCode() : 0);
        result = 31 * result + (next != null ? next.hashCode() : 0);
        return result;
    }

    @Test
    void hashCode_allFieldsNull() {
        // All constructor arguments are null; next stays null as well.
        Node node = new Node(null, null);
        // defaultPart is null by default, next is null.
        int actual = node.hashCode();
        // because every component contributes 0
        int expected = 0;
        assertEquals(expected, actual, "hashCode should be 0 when all fields are null");
    }

    @Test
    void hashCode_typeOnly() {
        // Use a real enum value as the type.
        Node.Type type = Node.Type.LITERAL;
        Node node = new Node(type, null);
        int actual = node.hashCode();
        int expected = expectedHash(type, null, null, null);
        assertEquals(expected, actual, "hashCode with only type set");
    }

    @Test
    void hashCode_typeAndPayload() {
        Node.Type type = Node.Type.LITERAL;
        String payload = "payload";
        Node node = new Node(type, payload);
        int actual = node.hashCode();
        int expected = expectedHash(type, payload, null, null);
        assertEquals(expected, actual, "hashCode with type and payload set");
    }

    @Test
    void hashCode_allNonNullFields() {
        Node.Type type = Node.Type.LITERAL;
        String payload = "payload";
        Integer defaultPart = 12345;
        // Create a real next node.
        Node next = new Node(Node.Type.LITERAL, "nextPayload");
        // Build the node using the three‑argument constructor and set the next link.
        Node node = new Node(type, payload, defaultPart);
        node.setNext(next);
        int actual = node.hashCode();
        int expected = expectedHash(type, payload, defaultPart, next);
        assertEquals(expected, actual, "hashCode with all fields non‑null");
    }

    @Test
    void hashCode_nextOnly() {
        // Type, payload and defaultPart are null; only next is non‑null.
        Node next = new Node(Node.Type.LITERAL, "nextPayload");
        Node node = new Node(null, null);
        node.setNext(next);
        int actual = node.hashCode();
        int expected = expectedHash(null, null, null, next);
        assertEquals(expected, actual, "hashCode with only next node set");
    }

//     @Test
//     void hashCode_typeHashCodeThrows() {
//         // Mock a Type whose hashCode throws an IllegalStateException.
//         Node.Type mockType = mock(Node.Type.class);
//         when(mockType.hashCode()).thenThrow(new IllegalStateException("type hashCode failure"));
//         Node node = new Node(mockType, null);
//         // The exception should propagate unchanged.
//         assertThrows(IllegalStateException.class, node::hashCode, "hashCode should propagate exception thrown by type.hashCode()");
//     }

    /**
     * Verify that {@link Node#hashCode()} propagates an exception thrown by the
     * {@code hashCode()} implementation of the {@code payload} object.
     */
    @Test
    void hashCode_payloadHashCodeThrows() {
        // A payload whose hashCode deliberately throws an exception.
        class BadPayload {

            @Override
            public int hashCode() {
                throw new IllegalStateException("payload hashCode failure");
            }
        }
        Node node = new Node(null, new BadPayload());
        // The exception should propagate unchanged.
        assertThrows(IllegalStateException.class, node::hashCode, "hashCode should propagate exception thrown by payload.hashCode()");
    }
}