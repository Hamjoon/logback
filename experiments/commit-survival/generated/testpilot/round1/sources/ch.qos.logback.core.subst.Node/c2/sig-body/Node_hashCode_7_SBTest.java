package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Node#hashCode()}.
 */
public class Node_hashCode_7_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // ---------- Scenario 1: all fields null ----------
        Node nodeAllNull = new Node() {}; // Node may be abstract; anonymous subclass works
        // No field is set, all remain null
        int expectedAllNull = 0; // each step adds 0, result stays 0
        assertEquals("hashCode should be 0 when all fields are null", expectedAllNull, nodeAllNull.hashCode());

        // ---------- Scenario 2: mixed null / non‑null fields ----------
        // Helper to set private fields via reflection
        java.util.function.BiConsumer<Node, Object> setField = (target, value) -> {
            try {
                String fieldName;
                if (value instanceof Node.Type) fieldName = "type";
                else if (value instanceof String) fieldName = "payload";
                else if (value instanceof Node) {
                    // decide between defaultPart and next based on target's current state
                    Field defaultPartField = Node.class.getDeclaredField("defaultPart");
                    defaultPartField.setAccessible(true);
                    if (defaultPartField.get(target) == null) {
                        fieldName = "defaultPart";
                    } else {
                        fieldName = "next";
                    }
                } else {
                    throw new IllegalArgumentException("Unsupported field value type");
                }
                Field f = Node.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Create defaultPart node
        Node defaultPart = new Node() {};
        setField.accept(defaultPart, "defaultPayload");

        // Create next node
        Node next = new Node() {};
        setField.accept(next, "nextPayload");

        // Main node with all fields non‑null
        Node node = new Node() {};
        setField.accept(node, Node.Type.LITERAL);          // type
        setField.accept(node, "mainPayload");              // payload
        // set defaultPart
        Field defaultPartField = Node.class.getDeclaredField("defaultPart");
        defaultPartField.setAccessible(true);
        defaultPartField.set(node, defaultPart);
        // set next
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(node, next);

        // Compute expected hashCode using the same algorithm as Node#hashCode()
        int result = (node.type != null ? node.type.hashCode() : 0);
        result = 31 * result + (node.payload != null ? node.payload.hashCode() : 0);
        result = 31 * result + (node.defaultPart != null ? node.defaultPart.hashCode() : 0);
        result = 31 * result + (node.next != null ? node.next.hashCode() : 0);
        int expectedMixed = result;

        assertEquals("hashCode should match manual calculation with mixed fields", expectedMixed, node.hashCode());

        // ---------- Scenario 3: change one field and ensure hashCode changes ----------
        // Change payload only
        setField.accept(node, "differentPayload");
        int changedResult = (node.type != null ? node.type.hashCode() : 0);
        changedResult = 31 * changedResult + (node.payload != null ? node.payload.hashCode() : 0);
        changedResult = 31 * changedResult + (node.defaultPart != null ? node.defaultPart.hashCode() : 0);
        changedResult = 31 * changedResult + (node.next != null ? node.next.hashCode() : 0);
        assertNotEquals("hashCode should change when a field changes", expectedMixed, node.hashCode());
        assertEquals("hashCode after payload change should match recomputed value", changedResult, node.hashCode());
    }
}
