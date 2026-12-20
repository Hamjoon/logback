package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Node#equals(Object)} implementation.
 * The test creates {@link Node} instances via reflection so that it does not depend on
 * the concrete constructors or the exact name of the {@code Type} enum.
 */
public class Node_equals_6_SBTest {

    @Test
    public void testEquals() throws Exception {
        // --------------------------------------------------------------------
        // Obtain the inner enum that represents the node type.
        // --------------------------------------------------------------------
        Class<?> typeEnum = Class.forName("ch.qos.logback.core.subst.Node$Type");
        Object[] typeConstants = typeEnum.getEnumConstants();
        assertTrue("Node.Type enum must have at least one constant", typeConstants.length > 0);
        Object typeLiteral = typeConstants[0]; // use the first constant for all nodes

        // --------------------------------------------------------------------
        // Helper to instantiate a Node via the (Type, String) constructor.
        // --------------------------------------------------------------------
        Constructor<?> ctor = null;
        for (Constructor<?> c : Node.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 2 && params[0] == typeEnum && params[1] == String.class) {
                ctor = c;
                break;
            }
        }
        assertNotNull("Expected a (Node.Type, String) constructor in Node", ctor);
        ctor.setAccessible(true);

        // --------------------------------------------------------------------
        // Create two identical nodes and verify they are equal.
        // --------------------------------------------------------------------
        Node nodeA = (Node) ctor.newInstance(typeLiteral, "payload");
        Node nodeB = (Node) ctor.newInstance(typeLiteral, "payload");
        assertTrue("Two nodes with same type and payload must be equal", nodeA.equals(nodeB));
        assertTrue("Equality must be symmetric", nodeB.equals(nodeA));

        // --------------------------------------------------------------------
        // Nodes differing only by payload must not be equal.
        // --------------------------------------------------------------------
        Node nodeDiffPayload = (Node) ctor.newInstance(typeLiteral, "different");
        assertFalse("Nodes with different payloads must not be equal", nodeA.equals(nodeDiffPayload));

        // --------------------------------------------------------------------
        // Nodes differing by defaultPart must not be equal.
        // --------------------------------------------------------------------
        Node defaultPart = (Node) ctor.newInstance(typeLiteral, "default");
        // set defaultPart on nodeB via reflection
        Field defaultPartField = Node.class.getDeclaredField("defaultPart");
        defaultPartField.setAccessible(true);
        defaultPartField.set(nodeB, defaultPart);
        assertFalse("Node with a defaultPart must not equal a node without one", nodeA.equals(nodeB));

        // --------------------------------------------------------------------
        // Nodes differing by next must not be equal.
        // --------------------------------------------------------------------
        // Reset nodeB's defaultPart to null for a clean comparison
        defaultPartField.set(nodeB, null);
        Node nextNode = (Node) ctor.newInstance(typeLiteral, "next");
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(nodeA, nextNode);
        assertFalse("Node with a next reference must not equal a node without one", nodeA.equals(nodeB));

        // --------------------------------------------------------------------
        // Equality must return false for null and for objects of other classes.
        // --------------------------------------------------------------------
        assertFalse("Node must not be equal to null", nodeA.equals(null));
        assertFalse("Node must not be equal to an unrelated object", nodeA.equals("some string"));
    }
}
