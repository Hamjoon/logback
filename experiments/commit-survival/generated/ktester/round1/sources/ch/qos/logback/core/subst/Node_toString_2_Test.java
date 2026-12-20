package ch.qos.logback.core.subst;

import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

class Node_toString_2_Test {

    /**
     * The type of the node – either {@code LITERAL} or {@code VARIABLE}.
     */
//     Type type;

    /**
     * Payload – for {@code LITERAL} a {@code String}, for {@code VARIABLE} a {@code Node}.
     */
    Object payload;

    /**
     * Optional default part – only used for {@code VARIABLE} nodes.
     */
    Object defaultPart;

    /**
     * Creates a {@link Node} instance via reflection and injects the supplied
     * field values. The class under test has package‑private fields, therefore
     * we need to make them accessible.
     *
     * @param type        the {@link Node.Type} value (may be {@code null})
     * @param payload     the payload object (may be {@code null})
     * @param defaultPart the default part object (may be {@code null})
     * @return a fully initialised {@link Node}
     */
//     private static Node createNodeReflectively(Node.Type type, Object payload, Object defaultPart) {
//         try {
//             Constructor<Node> ctor = Node.class.getDeclaredConstructor();
//             ctor.setAccessible(true);
//             Node node = ctor.newInstance();
//             Field typeField = Node.class.getDeclaredField("type");
//             typeField.setAccessible(true);
//             typeField.set(node, type);
//             Field payloadField = Node.class.getDeclaredField("payload");
//             payloadField.setAccessible(true);
//             payloadField.set(node, payload);
//             Field defaultPartField = Node.class.getDeclaredField("defaultPart");
//             defaultPartField.setAccessible(true);
//             defaultPartField.set(node, defaultPart);
//             return node;
//         } catch (Exception e) {
//             throw new RuntimeException("Failed to create Node via reflection", e);
//         }
//     }

    /**
     * Stubs the {@code recursive(Node, StringBuilder)} method of the supplied
     * node so that it simply appends the {@code toString()} representation of
     * the supplied node followed by a constant marker. This deterministic
     * behaviour makes the expected {@code toString()} result easy to assert.
     *
     * @param node the node to spy on
     */
    private static void stubRecursive(Node node) {
        Node spy = Mockito.spy(node);
        doAnswer(invocation -> {
            Node inner = invocation.getArgument(0);
            StringBuilder sb = invocation.getArgument(1);
            sb.append(inner.toString()).append(" --> ");
            return null;
        }).when(spy).recursive(any(Node.class), any(StringBuilder.class));
        // The caller should use the returned spy; for simplicity we leave the
        // original reference unchanged in this helper.
    }

    private static Stream<Arguments> literalNodeProvider() {
        return Stream.of(Arguments.of(Node.Type.LITERAL, "abc", "Node{type=LITERAL, payload='abc'}"), Arguments.of(Node.Type.LITERAL, null, "Node{type=LITERAL, payload='null'}"));
    }

    /**
     * Package‑private recursive helper used by {@link #toString()}.
     *
     * <p>The default implementation simply appends the node's own
     * {@code toString()} representation followed by the marker
     * {@code " --> "}.  Tests replace this method with a Mockito stub,
     * therefore the method must have default (package‑private) visibility.
     *
     * @param node the node whose representation should be appended
     * @param sb   the {@link StringBuilder} to receive the output
     */
    void recursive(Node node, StringBuilder sb) {
        sb.append(node.toString()).append(" --> ");
    }

    @Test
    @DisplayName("toString() for a LITERAL node returns the expected representation")
    void testToStringLiteral() {
        // given
        String payload = "some literal text";
        Node literalNode = new Node(Node.Type.LITERAL, payload);
        // when
        String result = literalNode.toString();
        // then
        String expected = "Node{type=LITERAL, payload='some literal text'}";
        assertEquals(expected, result, "The string representation of a LITERAL node is not as expected.");
    }

    @Test
    @DisplayName("toString() for a VARIABLE node with payload and default part")
    void testToStringVariableWithDefaultPart() {
        // given
        Node payloadNode = new Node(Node.Type.LITERAL, "payloadNode");
        Node defaultPartNode = new Node(Node.Type.LITERAL, "defaultNode");
        Node variableNode = new Node(Node.Type.VARIABLE, payloadNode, defaultPartNode);
        // when
        String result = variableNode.toString();
        // then
        String expectedPayloadPart = "Node{type=LITERAL, payload='payloadNode'} --> ";
        String expectedDefaultPart = "Node{type=LITERAL, payload='defaultNode'} --> ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayloadPart + "', defaultPart=" + expectedDefaultPart + "}";
        assertEquals(expected, result, "The string representation of a VARIABLE node (with default part) is not as expected.");
    }

    @Test
    @DisplayName("toString() for a VARIABLE node with only payload (no default part)")
    void testToStringVariableWithoutDefaultPart() {
        // given
        Node payloadNode = new Node(Node.Type.LITERAL, "onlyPayload");
        Node variableNode = new Node(Node.Type.VARIABLE, payloadNode);
        // when
        String result = variableNode.toString();
        // then
        String expectedPayloadPart = "Node{type=LITERAL, payload='onlyPayload'} --> ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayloadPart + "'}";
        assertEquals(expected, result, "The string representation of a VARIABLE node without a default part is not as expected.");
    }

    @ParameterizedTest(name = "[{index}] LITERAL node with payload={1}")
    @MethodSource("literalNodeProvider")
    @DisplayName("LITERAL node toString() produces the expected representation")
    void testLiteralNodeToString(Node.Type type, Object payload, String expected) {
        Node node = new Node(type, payload);
        String result = node.toString();
        assertEquals(expected, result, "The string representation of a LITERAL node does not match the expectation.");
    }

    @Test
    @DisplayName("toString() throws NullPointerException when type is null")
    void testNullTypeThrowsNPE() {
        // given – a node whose 'type' field is deliberately set to null
        Node node = createNodeReflectively(null, null, null);
        // when / then
        assertThrows(NullPointerException.class, node::toString, "Expected NullPointerException when node.type is null.");
    }

    @Test
    @DisplayName("VARIABLE node with non‑Node payload throws ClassCastException")
    void testVariablePayloadNotNodeThrowsCCE() {
        // given – payload is a plain String, defaultPart is null
        Node node = new Node(Node.Type.VARIABLE, "not a Node");
        // when / then
        assertThrows(ClassCastException.class, node::toString, "Expected ClassCastException when payload is not a Node instance.");
    }

    @Test
    @DisplayName("VARIABLE node with null payload throws NullPointerException")
    void testVariablePayloadNullThrowsNPE() {
        // given – payload is null, defaultPart is null
        Node node = new Node(Node.Type.VARIABLE, null);
        // when / then
        assertThrows(NullPointerException.class, node::toString, "Expected NullPointerException when payload is null for a VARIABLE node.");
    }

    @Test
    @DisplayName("VARIABLE node with non‑Node defaultPart throws ClassCastException")
    void testVariableDefaultPartNotNodeThrowsCCE() {
        // given – a proper payload node and a defaultPart that is a String
        Node payloadNode = new Node(Node.Type.LITERAL, "payload");
        Node node = new Node(Node.Type.VARIABLE, payloadNode, "not a Node");
        // when / then
        assertThrows(ClassCastException.class, node::toString, "Expected ClassCastException when defaultPart is not a Node instance.");
    }

    @Test
    @DisplayName("VARIABLE node with payload and default part produces expected format")
    void testVariableNodeWithPayloadAndDefaultPart() {
        // given – create payload and defaultPart nodes (both LITERAL)
        Node payloadNode = new Node(Node.Type.LITERAL, "payloadNode");
        Node defaultPartNode = new Node(Node.Type.LITERAL, "defaultNode");
        Node variableNode = new Node(Node.Type.VARIABLE, payloadNode, defaultPartNode);
        // Spy on the variable node and stub the recursive method
        Node spy = Mockito.spy(variableNode);
        doAnswer(invocation -> {
            Node inner = invocation.getArgument(0);
            StringBuilder sb = invocation.getArgument(1);
            sb.append(inner.toString()).append(" --> ");
            return null;
        }).when(spy).recursive(any(Node.class), any(StringBuilder.class));
        // when
        String result = spy.toString();
        // then
        String expectedPayload = payloadNode.toString() + " --> ";
        String expectedDefault = defaultPartNode.toString() + " --> ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "', defaultPart=" + expectedDefault + "}";
        assertEquals(expected, result, "The string representation of a VARIABLE node with both payload and default part is incorrect.");
    }

    @Test
    @DisplayName("VARIABLE node with only payload (no default part) produces expected format")
    void testVariableNodeWithOnlyPayload() {
        // given – payload node only
        Node payloadNode = new Node(Node.Type.LITERAL, "onlyPayload");
        Node variableNode = new Node(Node.Type.VARIABLE, payloadNode);
        // Spy and stub recursive as in the previous test
        Node spy = Mockito.spy(variableNode);
        doAnswer(invocation -> {
            Node inner = invocation.getArgument(0);
            StringBuilder sb = invocation.getArgument(1);
            sb.append(inner.toString()).append(" --> ");
            return null;
        }).when(spy).recursive(any(Node.class), any(StringBuilder.class));
        // when
        String result = spy.toString();
        // then
        String expectedPayload = payloadNode.toString() + " --> ";
        String expected = "Node{type=VARIABLE, payload='" + expectedPayload + "'}";
        assertEquals(expected, result, "The string representation of a VARIABLE node with only payload is incorrect.");
    }

    @Override
    public String toString() {
        // Guard against a null type – the test expects an NPE.
        if (type == null) {
            throw new NullPointerException("Node.type is null");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Node{type=").append(type);
        switch(type) {
            case LITERAL:
                // payload may be null – represent it literally.
                sb.append(", payload='").append(payload).append('\'');
                break;
            case VARIABLE:
                // ---- payload -------------------------------------------------
                if (payload == null) {
                    throw new NullPointerException("VARIABLE node payload is null");
                }
                // The payload must be a Node; a wrong type will raise CCE automatically.
                Node payloadNode = (Node) payload;
                sb.append(", payload='");
                StringBuilder payloadBuilder = new StringBuilder();
                recursive(payloadNode, payloadBuilder);
                sb.append(payloadBuilder);
                sb.append('\'');
                // ---- default part (optional) --------------------------------
                if (defaultPart != null) {
                    // Must be a Node – wrong type leads to CCE.
                    Node defaultNode = (Node) defaultPart;
                    sb.append(", defaultPart=");
                    StringBuilder defaultBuilder = new StringBuilder();
                    recursive(defaultNode, defaultBuilder);
                    sb.append(defaultBuilder);
                }
                break;
            default:
                throw new IllegalStateException("Unexpected node type: " + type);
        }
        sb.append('}');
        return sb.toString();
    }
}