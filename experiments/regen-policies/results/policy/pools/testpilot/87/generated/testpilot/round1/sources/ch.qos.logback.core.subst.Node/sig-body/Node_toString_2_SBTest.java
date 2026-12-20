package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#toString()}.
 */
public class Node_toString_2_SBTest {

    @Test
    public void testToString() throws Exception {
        // -----------------------------------------------------------------
        // 1. LITERAL node – simple case
        // -----------------------------------------------------------------
        // Obtain the enum constants
        Node.NodeType LITERAL = Node.NodeType.LITERAL;
        Node.NodeType VARIABLE = Node.NodeType.VARIABLE;

        // Try to use a (type, payload) constructor if it exists; otherwise fall back to the default ctor.
        Constructor<Node> twoArgCtor;
        try {
            twoArgCtor = Node.class.getDeclaredConstructor(Node.NodeType.class, Object.class);
            twoArgCtor.setAccessible(true);
        } catch (NoSuchMethodException e) {
            // No such constructor – use the no‑arg constructor and set fields via reflection.
            twoArgCtor = null;
        }

        Node literalNode;
        if (twoArgCtor != null) {
            literalNode = twoArgCtor.newInstance(LITERAL, "hello");
        } else {
            literalNode = Node.class.getDeclaredConstructor().newInstance();
            Field typeField = Node.class.getDeclaredField("type");
            Field payloadField = Node.class.getDeclaredField("payload");
            typeField.setAccessible(true);
            payloadField.setAccessible(true);
            typeField.set(literalNode, LITERAL);
            payloadField.set(literalNode, "hello");
        }

        String literalString = literalNode.toString();
        assertEquals("Node{type=LITERAL, payload='hello'}", literalString);

        // -----------------------------------------------------------------
        // 2. VARIABLE node – with payload and default part
        // -----------------------------------------------------------------
        // Build the inner literal nodes that will be used as payload and default part.
        Node payloadLiteral = (twoArgCtor != null)
                ? twoArgCtor.newInstance(LITERAL, "value")
                : createNodeViaReflection(LITERAL, "value");

        Node defaultLiteral = (twoArgCtor != null)
                ? twoArgCtor.newInstance(LITERAL, "default")
                : createNodeViaReflection(LITERAL, "default");

        // Create the VARIABLE node (payload = payloadLiteral, defaultPart = defaultLiteral)
        Node variableNode;
        if (twoArgCtor != null) {
            variableNode = twoArgCtor.newInstance(VARIABLE, payloadLiteral);
        } else {
            variableNode = Node.class.getDeclaredConstructor().newInstance();
            Field typeField = Node.class.getDeclaredField("type");
            Field payloadField = Node.class.getDeclaredField("payload");
            typeField.setAccessible(true);
            payloadField.setAccessible(true);
            typeField.set(variableNode, VARIABLE);
            payloadField.set(variableNode, payloadLiteral);
        }

        // Set the defaultPart field via reflection (if it exists)
        try {
            Field defaultPartField = Node.class.getDeclaredField("defaultPart");
            defaultPartField.setAccessible(true);
            defaultPartField.set(variableNode, defaultLiteral);
        } catch (NoSuchFieldException ignored) {
            // If the implementation does not have a defaultPart field, the test will still verify the
            // payload handling.
        }

        String variableString = variableNode.toString();
        // Expected format: Node{type=VARIABLE, payload='value', defaultPart=default}
        assertEquals("Node{type=VARIABLE, payload='value', defaultPart=default}", variableString);
    }

    /**
     * Helper that creates a {@link Node} instance via reflection when a suitable constructor
     * is not available.
     */
    private static Node createNodeViaReflection(Node.NodeType type, String payload) throws Exception {
        Node node = Node.class.getDeclaredConstructor().newInstance();
        Field typeField = Node.class.getDeclaredField("type");
        Field payloadField = Node.class.getDeclaredField("payload");
        typeField.setAccessible(true);
        payloadField.setAccessible(true);
        typeField.set(node, type);
        payloadField.set(node, payload);
        return node;
    }
}
