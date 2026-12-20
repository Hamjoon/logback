package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class Node_toString_2_Test {

    /**
     * Subclass that overrides recursive to always throw IllegalStateException.
     */
    static class FaultyNode extends Node {

        FaultyNode(Node.Type type, Object payload) {
            super(type, payload);
        }

        @Override
        void recursive(Node n, StringBuilder sb) {
            throw new IllegalStateException("forced failure");
        }
    }

    /**
     * Parameter source for LITERAL‑type tests (non‑null and null payload).
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> literalProvider() {
        return Stream.of(Arguments.of("literalValue", "Node{type=LITERAL, payload='literalValue'}", "Node with type LITERAL and a non‑null payload string."), Arguments.of(null, "Node{type=LITERAL, payload='null'}", "Node with type LITERAL and a null payload."));
    }

    @Test
    void toString_literalNode_returnsExpectedString() {
        // GIVEN
        Node literalNode = new Node(Node.Type.LITERAL, "some literal");
        // WHEN
        String result = literalNode.toString();
        // THEN
        String expected = "Node{type=LITERAL, payload='some literal'}";
        assertEquals(expected, result);
    }

    @Test
    void toString_variableNodeWithoutDefaultPart_returnsExpectedString() {
        // GIVEN
        Node payloadNode = new Node(Node.Type.LITERAL, "payload");
        Node variableNode = new Node(Node.Type.VARIABLE, payloadNode);
        // WHEN
        String result = variableNode.toString();
        // THEN
        // payloadBuf will contain the payload node's toString followed by " --> "
        String payloadPart = "Node{type=LITERAL, payload='payload'} --> ";
        String expected = "Node{type=VARIABLE, payload='" + payloadPart + "'}";
        assertEquals(expected, result);
    }

    @Test
    void toString_variableNodeWithDefaultPart_returnsExpectedString() {
        // GIVEN
        Node payloadNode = new Node(Node.Type.LITERAL, "payload");
        Node defaultNode = new Node(Node.Type.LITERAL, "default");
        Node variableNode = new Node(Node.Type.VARIABLE, payloadNode, defaultNode);
        // WHEN
        String result = variableNode.toString();
        // THEN
        // Both payload and defaultPart are processed by recursive()
        String payloadPart = "Node{type=LITERAL, payload='payload'} --> ";
        String defaultPart = "Node{type=LITERAL, payload='default'} --> ";
        String expected = "Node{type=VARIABLE, payload='" + payloadPart + "', defaultPart=" + defaultPart + "}";
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("literalProvider")
    void toString_literalCases(String payload, String expected, String description) {
        // GIVEN
        Node node = new Node(Node.Type.LITERAL, payload);
        // WHEN
        String result = node.toString();
        // THEN
        assertEquals(expected, result, description);
    }

    @Test
    void toString_variableWithLiteralPayloadOnly() {
        // GIVEN
        Node inner = new Node(Node.Type.LITERAL, "inner");
        Node variable = new Node(Node.Type.VARIABLE, inner);
        // WHEN
        String result = variable.toString();
        // THEN
        String expected = "Node{type=VARIABLE, payload='Node{type=LITERAL, payload='inner'} --> '}";
        assertEquals(expected, result);
    }

    @Test
    void toString_variableWithLiteralPayloadAndDefaultPart() {
        // GIVEN
        Node payload = new Node(Node.Type.LITERAL, "inner");
        Node defaultPart = new Node(Node.Type.LITERAL, "def");
        Node variable = new Node(Node.Type.VARIABLE, payload, defaultPart);
        // WHEN
        String result = variable.toString();
        // THEN
        String expected = "Node{type=VARIABLE, payload='Node{type=LITERAL, payload='inner'} --> ', defaultPart=Node{type=LITERAL, payload='def'} --> }";
        assertEquals(expected, result);
    }

    @Test
    void toString_variableWithNestedVariablePayload() {
        // GIVEN
        Node deepLiteral = new Node(Node.Type.LITERAL, "deep");
        Node innerVariable = new Node(Node.Type.VARIABLE, deepLiteral);
        Node outerVariable = new Node(Node.Type.VARIABLE, innerVariable);
        // WHEN
        String result = outerVariable.toString();
        // THEN
        String expected = "Node{type=VARIABLE, payload='Node{type=VARIABLE, payload='Node{type=LITERAL, payload='deep'} --> '} --> '}";
        assertEquals(expected, result);
    }

    @Test
    void toString_variableWithNullPayload_throwsNPE() {
        // GIVEN
        Node variable = new Node(Node.Type.VARIABLE, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, variable::toString, "Variable node with null payload should throw NPE when recursive() is invoked.");
    }

    @Test
    void toString_nullType_returnsNull() throws Exception {
        // GIVEN
        Node node = new Node(Node.Type.LITERAL, "ignored");
        // Use reflection to set the type field to null
        Field typeField = Node.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(node, null);
        // WHEN
        String result = node.toString();
        // THEN
        assertNull(result, "When type is null the method should fall through and return null.");
    }

//     @Test
//     void toString_literalPayloadToStringThrowsRuntimeException() {
//         // GIVEN
//         Object badPayload = mock(Object.class);
//         when(badPayload.toString()).thenThrow(new RuntimeException("boom"));
//         Node node = new Node(Node.Type.LITERAL, badPayload);
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, node::toString);
//         assertEquals("boom", ex.getMessage());
//     }

    @Test
    void toString_variablePayloadNotNode_throwsClassCastException() {
        // GIVEN
        Node variable = new Node(Node.Type.VARIABLE, "I am not a Node");
        // WHEN / THEN
        assertThrows(ClassCastException.class, variable::toString);
    }

    @Test
    void toString_variableDefaultPartNotNode_throwsClassCastException() throws Exception {
        // GIVEN
        Node payload = new Node(Node.Type.LITERAL, "payload");
        Node variable = new Node(Node.Type.VARIABLE, payload);
        // Use reflection to replace defaultPart with a non‑Node object
        Field defField = Node.class.getDeclaredField("defaultPart");
        defField.setAccessible(true);
        defField.set(variable, "not a node");
        // WHEN / THEN
        assertThrows(ClassCastException.class, variable::toString);
    }

    @Test
    void toString_recursiveOverrideThrowsIllegalStateException() {
        // GIVEN
        Node payload = new Node(Node.Type.LITERAL, "inner");
        FaultyNode node = new FaultyNode(Node.Type.VARIABLE, payload);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, node::toString);
        assertEquals("forced failure", ex.getMessage());
    }

    @Test
    void toString_cyclicReference_causesStackOverflowError() throws Exception {
        // GIVEN
        Node cyclic = new Node(Node.Type.VARIABLE, null);
        // make payload point to itself (cycle)
        Field payloadField = Node.class.getDeclaredField("payload");
        payloadField.setAccessible(true);
        payloadField.set(cyclic, cyclic);
        // WHEN / THEN
        assertThrows(StackOverflowError.class, cyclic::toString, "A cyclic payload should eventually cause StackOverflowError.");
    }
}