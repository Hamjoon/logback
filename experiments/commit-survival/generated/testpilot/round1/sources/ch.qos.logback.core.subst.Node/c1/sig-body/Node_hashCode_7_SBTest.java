package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Node#hashCode()}.
 */
public class Node_hashCode_7_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // -----------------------------------------------------------------
        // 1) Node with all fields non‑null
        // -----------------------------------------------------------------
        Node node = new Node(Node.NodeType.LITERAL, "payload") {
            @Override
            public void evaluate(StringBuilder sbuf, PropertyContainer container, int depth) {
                // no‑op for test
            }
        };

        Node defaultPart = new Node(Node.NodeType.SIMPLE, "def") {
            @Override
            public void evaluate(StringBuilder sbuf, PropertyContainer container, int depth) {
                // no‑op for test
            }
        };

        Node next = new Node(Node.NodeType.LITERAL, "next") {
            @Override
            public void evaluate(StringBuilder sbuf, PropertyContainer container, int depth) {
                // no‑op for test
            }
        };

        // set the package‑private fields via reflection
        setField(node, "defaultPart", defaultPart);
        setField(node, "next", next);

        // compute the expected hash code using the same algorithm as the
        // implementation under test
        int expected = hashCodeOf(node);
        assertEquals("Hash code with all fields set should match the manual calculation",
                expected, node.hashCode());

        // -----------------------------------------------------------------
        // 2) Node with all fields null
        // -----------------------------------------------------------------
        Node nodeAllNull = new Node(null, null) {
            @Override
            public void evaluate(StringBuilder sbuf, PropertyContainer container, int depth) {
                // no‑op for test
            }
        };
        // defaultPart and next are already null; no need to set them

        int expectedAllNull = hashCodeOf(nodeAllNull);
        assertEquals("Hash code with all fields null should be 0", expectedAllNull, nodeAllNull.hashCode());
    }

    // -----------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------

    /**
     * Replicates the hashCode algorithm from {@link Node#hashCode()} using
     * reflection to read the fields.
     */
    private static int hashCodeOf(Node n) throws Exception {
        Object type = getField(n, "type");
        Object payload = getField(n, "payload");
        Object defaultPart = getField(n, "defaultPart");
        Object next = getField(n, "next");

        int result = (type != null) ? type.hashCode() : 0;
        result = 31 * result + ((payload != null) ? payload.hashCode() : 0);
        result = 31 * result + ((defaultPart != null) ? defaultPart.hashCode() : 0);
        result = 31 * result + ((next != null) ? next.hashCode() : 0);
        return result;
    }

    /**
     * Sets a (possibly private) field on the given object.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Retrieves a (possibly private) field value from the given object.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
