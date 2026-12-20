package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class Node_equals_2_Test {

    // Simple payload objects used across tests
    private static final String PAYLOAD_A = "payloadA";

    private static final String PAYLOAD_B = "payloadB";

    private static final String DEFAULT_A = "defaultA";

    private static final String DEFAULT_B = "defaultB";

    // Nodes that are reused in several tests
    private Node baseNode;

    private Node identicalNode;

    private Node differentTypeNode;

    private Node differentPayloadNode;

    private Node differentDefaultNode;

    private Node differentNextNode;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Build the node graph using the helper that creates a Node via the
         * no‑arg constructor and then sets the fields reflectively.
         */
        Node next = createNode(null, "nextPayload", null, null);
        baseNode = createNode(null, PAYLOAD_A, DEFAULT_A, next);
        Node nextCopy = createNode(null, "nextPayload", null, null);
        identicalNode = createNode(null, PAYLOAD_A, DEFAULT_A, nextCopy);
        // 1. Different {@code type}
        Node.Type someOtherType = Node.Type.values().length > 0 ? // pick any existing enum constant
        Node.Type.values()[0] : // fallback – should never happen
        null;
        differentTypeNode = createNode(someOtherType, PAYLOAD_A, DEFAULT_A, createNode(null, "nextPayload", null, null));
        // 2. Different {@code payload}
        differentPayloadNode = createNode(null, PAYLOAD_B, DEFAULT_A, createNode(null, "nextPayload", null, null));
        // 3. Different {@code defaultPart}
        differentDefaultNode = createNode(null, PAYLOAD_A, DEFAULT_B, createNode(null, "nextPayload", null, null));
        // 4. Different {@code next} chain
        differentNextNode = createNode(null, PAYLOAD_A, DEFAULT_A, createNode(null, "differentNext", null, null));
    }

    /**
     * Creates a {@link Node} instance using the no‑arg constructor (made accessible
     * via reflection) and sets the supplied fields.
     *
     * @param type        the {@code Node.Type} value; may be {@code null}
     * @param payload     the payload object; may be {@code null}
     * @param defaultPart the default part object; may be {@code null}
     * @param next        the next node in the chain; may be {@code null}
     * @return a fully initialised {@link Node}
     */
    private Node createNode(Object type, Object payload, Object defaultPart, Node next) {
        try {
            Constructor<Node> ctor = Node.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            Node node = ctor.newInstance();
            // set package‑private fields directly via reflection
            Field typeField = Node.class.getDeclaredField("type");
            typeField.setAccessible(true);
            typeField.set(node, type);
            Field payloadField = Node.class.getDeclaredField("payload");
            payloadField.setAccessible(true);
            payloadField.set(node, payload);
            Field defaultPartField = Node.class.getDeclaredField("defaultPart");
            defaultPartField.setAccessible(true);
            defaultPartField.set(node, defaultPart);
            // use the public setter for the linked node (if it exists)
            node.setNext(next);
            return node;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test Node instance", e);
        }
    }

    @Test
    void equalsSameReference_returnsTrue() {
        // Reflexivity: an object must be equal to itself.
        assertTrue(baseNode.equals(baseNode), "A node must be equal to itself");
    }

    @Test
    void equalsNull_returnsFalse() {
        // Comparison with {@code null} must return {@code false}.
        assertFalse(baseNode.equals(null), "A node must not be equal to null");
    }

    @Test
    void equalsDifferentClass_returnsFalse() {
        // Objects of unrelated classes must not be considered equal.
        assertFalse(baseNode.equals("some string"), "A node must not be equal to an object of another class");
    }

    @Test
    void equalsDifferentType_returnsFalse() {
        assertFalse(baseNode.equals(differentTypeNode), "Nodes with different 'type' must not be equal");
    }

    @Test
    void equalsDifferentPayload_returnsFalse() {
        assertFalse(baseNode.equals(differentPayloadNode), "Nodes with different 'payload' must not be equal");
    }

    @Test
    void equalsDifferentDefaultPart_returnsFalse() {
        assertFalse(baseNode.equals(differentDefaultNode), "Nodes with different 'defaultPart' must not be equal");
    }

    @Test
    void equalsDifferentNext_returnsFalse() {
        assertFalse(baseNode.equals(differentNextNode), "Nodes with different 'next' chain must not be equal");
    }

    @Test
    void equalsAllFieldsEqual_returnsTrue() {
        assertTrue(baseNode.equals(identicalNode), "Nodes with identical fields and next chain must be equal");
    }
}
