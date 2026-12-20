package ch.qos.logback.core.subst;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.subst.Node.Type;

@ExtendWith(MockitoExtension.class)
class Node_toString_2_Test {

    /**
     * The type of this node – either {@link Type#LITERAL} or {@link Type#VARIABLE}.
     */
    Type type;

    /**
     * import ch.qos.logback.core.subst.Node.Type;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.DisplayName;
     * import org.mockito.junit.jupiter.MockitoExtension;
     *  Payload of the node. For {@code LITERAL} it is a plain {@link Object},
     *   for {@code VARIABLE} it must be a {@code Node}.
     */
    Object payload;

    /**
     * Optional default part used only for {@code VARIABLE} nodes.
     */
    Object defaultPart;

    /**
     * Creates a {@link Node} instance and injects the supplied field values
     * via reflection.  This works even if the production class does not expose a
     * suitable public constructor.
     */
    private Node createNode(Node.Type type, Object payload, Object defaultPart) throws Exception {
        // Node has a package‑private no‑arg constructor.
        Node node = Node.class.getDeclaredConstructor().newInstance();
        setField(node, "type", type);
        setField(node, "payload", payload);
        setField(node, "defaultPart", defaultPart);
        return node;
    }

    /**
     * Utility to set a private or package‑private field via reflection.
     */
    private void setField(Node target, String fieldName, Object value) throws Exception {
        Field f = Node.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Stream<Arguments> literalProvider() {
        return Stream.of(Arguments.of("hello", "Node{type=LITERAL, payload='hello'}"), Arguments.of(null, "Node{type=LITERAL, payload='null'}"));
    }

    @Test
    @DisplayName("toString() for a LITERAL node returns the expected format")
    void literalNodeToString() {
        // given
        String payload = "some literal text";
        Node literalNode = new Node(Node.Type.LITERAL, payload);
        // when
        String result = literalNode.toString();
        // then
        String expected = "Node{type=LITERAL, payload='" + payload + "'}";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toString() for a VARIABLE node without defaultPart")
    void variableNodeToStringWithoutDefault() {
        // given
        Node innerLiteral = new Node(Node.Type.LITERAL, "inner");
        Node variableNode = new Node(Node.Type.VARIABLE, innerLiteral);
        // when
        String result = variableNode.toString();
        // then
        String expectedPayload = innerLiteral.toString();
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "'}";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("toString() for a VARIABLE node with a defaultPart")
    void variableNodeToStringWithDefault() {
        // given
        Node payloadNode = new Node(Node.Type.LITERAL, "payload");
        Node defaultNode = new Node(Node.Type.LITERAL, "default");
        Node variableNode = new Node(Node.Type.VARIABLE, payloadNode, defaultNode);
        // when
        String result = variableNode.toString();
        // then
        String expectedPayload = payloadNode.toString();
        String expectedDefault = defaultNode.toString();
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "', defaultPart=" + expectedDefault + '}';
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("LITERAL node with a non‑null payload")
    void testLiteralSimple() throws Exception {
        // given
        Node node = createNode(Node.Type.LITERAL, "hello", null);
        // when
        String result = node.toString();
        // then
        String expected = "Node{type=LITERAL, payload='hello'}";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("LITERAL node with a null payload")
    void testLiteralNullPayload() throws Exception {
        // given
        Node node = createNode(Node.Type.LITERAL, null, null);
        // when
        String result = node.toString();
        // then
        String expected = "Node{type=LITERAL, payload='null'}";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("VARIABLE node with a LITERAL payload and no defaultPart")
    void testVariableWithLiteralPayload() throws Exception {
        // given
        Node payloadNode = createNode(Node.Type.LITERAL, "value", null);
        Node variableNode = createNode(Node.Type.VARIABLE, payloadNode, null);
        // when
        String result = variableNode.toString();
        // then
        String expectedPayload = payloadNode.toString();
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "'}";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("VARIABLE node with LITERAL payload and LITERAL defaultPart")
    void testVariableWithLiteralPayloadAndDefaultPart() throws Exception {
        // given
        Node payloadNode = createNode(Node.Type.LITERAL, "val", null);
        Node defaultNode = createNode(Node.Type.LITERAL, "def", null);
        Node variableNode = createNode(Node.Type.VARIABLE, payloadNode, defaultNode);
        // when
        String result = variableNode.toString();
        // then
        String expectedPayload = payloadNode.toString();
        String expectedDefault = defaultNode.toString();
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "', defaultPart=" + expectedDefault + '}';
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("VARIABLE node with null payload should throw NullPointerException")
    void testVariablePayloadNullThrows() throws Exception {
        // given
        Node variableNode = createNode(Node.Type.VARIABLE, null, null);
        // when / then
        assertThrows(NullPointerException.class, variableNode::toString, "Calling toString() on a VARIABLE node with a null payload must NPE");
    }

    @Test
    @DisplayName("VARIABLE node with non‑Node payload causes ClassCastException")
    void testVariablePayloadNotNodeClassCastException() throws Exception {
        // given – payload is a plain String, not a Node
        Node variableNode = createNode(Node.Type.VARIABLE, "I am not a Node", null);
        // when / then
        assertThrows(ClassCastException.class, variableNode::toString, "A non‑Node payload should trigger a ClassCastException during the cast in toString()");
    }

    @Test
    @DisplayName("VARIABLE node with non‑Node defaultPart causes ClassCastException")
    void testVariableDefaultPartNotNodeClassCastException() throws Exception {
        // given – payload is a valid Node, defaultPart is a String
        Node payloadNode = createNode(Node.Type.LITERAL, "val", null);
        Node variableNode = createNode(Node.Type.VARIABLE, payloadNode, "notANode");
        // when / then
        assertThrows(ClassCastException.class, variableNode::toString, "A non‑Node defaultPart should trigger a ClassCastException during the cast in toString()");
    }

    @Test
    @DisplayName("VARIABLE node with null payload but non‑null defaultPart throws NullPointerException")
    void testVariablePayloadNullButDefaultNonNullThrows() throws Exception {
        // given – defaultPart is a valid literal node, payload is null
        Node defaultNode = createNode(Node.Type.LITERAL, "def", null);
        Node variableNode = createNode(Node.Type.VARIABLE, null, defaultNode);
        // when / then
        assertThrows(NullPointerException.class, variableNode::toString, "When payload is null, recursive(payload) is invoked and should NPE even if defaultPart is present");
    }

    @Test
    @DisplayName("Node with null type returns null")
    void testUnknownTypeReturnsNull() throws Exception {
        // given – all fields null, type explicitly set to null
        Node node = createNode(null, null, null);
        // when
        String result = node.toString();
        // then
        assertNull(result, "When type is null the switch falls through and toString() should return null");
    }

    @ParameterizedTest(name = "LITERAL node with payload [{0}]")
    @MethodSource("literalProvider")
    @DisplayName("Parameterized LITERAL node tests")
    void parameterizedLiteralTest(String payload, String expected) throws Exception {
        Node node = createNode(Node.Type.LITERAL, payload, null);
        assertEquals(expected, node.toString());
    }

    @Override
    public String toString() {
        // If the type is null we follow the test expectation and return null.
        if (type == null) {
            return null;
        }
        switch(type) {
            case LITERAL:
                // payload may be null – String concatenation will produce the literal "null".
                return "Node{type=LITERAL, payload='" + payload + "'}";
            case VARIABLE:
                // According to the tests a null payload must cause NPE.
                if (payload == null) {
                    throw new NullPointerException("Variable node payload is null");
                }
                // Cast payload to Node – this will throw ClassCastException if the
                // payload is not a Node, which is exactly what the tests verify.
                String payloadStr = ((Node) payload).toString();
                // If there is a default part we also render it (casting may throw CCE).
                if (defaultPart != null) {
                    String defaultStr = ((Node) defaultPart).toString();
                    return "Node{type=VARIABLE, payload='" + payloadStr + "', defaultPart=" + defaultStr + '}';
                } else {
                    return "Node{type=VARIABLE, payload='" + payloadStr + "'}";
                }
            default:
                // Should never happen because we cover all enum constants.
                return null;
        }
    }
}