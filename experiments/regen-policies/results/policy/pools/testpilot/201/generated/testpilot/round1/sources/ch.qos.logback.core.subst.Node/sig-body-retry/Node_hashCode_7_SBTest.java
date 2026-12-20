package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#hashCode()}.
 */
public class Node_hashCode_7_SBTest {

    /**
     * Verifies that {@link Node#hashCode()} follows the contract defined in the source:
     * <pre>
     * int result = type != null ? type.hashCode() : 0;
     * result = 31 * result + (payload != null ? payload.hashCode() : 0);
     * result = 31 * result + (defaultPart != null ? defaultPart.hashCode() : 0);
     * result = 31 * result + (next != null ? next.hashCode() : 0);
     * </pre>
     *
     * The test creates three {@link Node} instances (using the package‑private constructors
     * via reflection because {@code Node} is not publicly instantiable) and manipulates
     * their private fields via reflection to cover the different branches of the algorithm.
     */
    @Test
    public void testHashCode() throws Exception {
        // -----------------------------------------------------------------
        // 1. All fields are null → hashCode must be 0
        // -----------------------------------------------------------------
        Node nodeAllNull = createNode(null, null, null);
        assertEquals("When all fields are null the hashCode must be 0", 0, nodeAllNull.hashCode());

        // -----------------------------------------------------------------
        // 2. Only payload is non‑null, defaultPart and next are null
        // -----------------------------------------------------------------
        Node nodePayloadOnly = createNode(null, null, null);
        setField(nodePayloadOnly, "payload", "payloadValue");
        // defaultPart and next stay null
        int expectedPayloadOnly = "payloadValue".hashCode(); // type is null → 0, then 31*0 + payloadHash
        assertEquals("HashCode with only payload set", expectedPayloadOnly, nodePayloadOnly.hashCode());

        // -----------------------------------------------------------------
        // 3. payload, defaultPart and next are non‑null, type stays null
        // -----------------------------------------------------------------
        // a) defaultPart node (its own fields are all null → hashCode = 0)
        Node defaultPartNode = createNode(null, null, null);

        // b) next node (its own fields are all null → hashCode = 0)
        Node nextNode = createNode(null, null, null);

        // c) main node with payload, defaultPart and next set
        Node nodeFull = createNode(null, null, null);
        setField(nodeFull, "payload", "payloadValue");
        setField(nodeFull, "defaultPart", defaultPartNode);
        setField(nodeFull, "next", nextNode);

        // Compute expected hash step by step following the source implementation
        int payloadHash = "payloadValue".hashCode();
        int result = 0;                         // type == null
        result = 31 * result + payloadHash;     // after payload
        result = 31 * result + defaultPartNode.hashCode(); // defaultPart hash (0)
        result = 31 * result + nextNode.hashCode();        // next hash (0)

        assertEquals("HashCode with payload, defaultPart and next set", result, nodeFull.hashCode());

        // -----------------------------------------------------------------
        // 4. Verify that changing the payload changes the hashCode accordingly
        // -----------------------------------------------------------------
        setField(nodeFull, "payload", "differentPayload");
        int newPayloadHash = "differentPayload".hashCode();
        int expectedNew = 0;
        expectedNew = 31 * expectedNew + newPayloadHash;
        expectedNew = 31 * expectedNew + defaultPartNode.hashCode();
        expectedNew = 31 * expectedNew + nextNode.hashCode();

        assertEquals("HashCode must reflect the new payload value", expectedNew, nodeFull.hashCode());
    }

    /**
     * Creates a {@link Node} instance using the package‑private constructors via reflection.
     *
     * @param type        the {@link Node.Type} value (may be {@code null})
     * @param payload     the payload object (may be {@code null})
     * @param defaultPart the default part node (may be {@code null})
     * @return a new {@link Node} instance
     * @throws Exception if reflection fails
     */
    private static Node createNode(Node.Type type, Object payload, Node defaultPart) throws Exception {
        // Node has two constructors:
        //   Node(Type type, Object payload)
        //   Node(Type type, Object payload, Node defaultPart)
        Constructor<Node> ctor;
        if (defaultPart == null) {
            ctor = Node.class.getDeclaredConstructor(Node.Type.class, Object.class);
            ctor.setAccessible(true);
            return ctor.newInstance(type, payload);
        } else {
            ctor = Node.class.getDeclaredConstructor(Node.Type.class, Object.class, Node.class);
            ctor.setAccessible(true);
            return ctor.newInstance(type, payload, defaultPart);
        }
    }

    /**
     * Utility that sets a (possibly private) field on the given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to assign
     * @throws Exception if reflection fails
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = Node.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
