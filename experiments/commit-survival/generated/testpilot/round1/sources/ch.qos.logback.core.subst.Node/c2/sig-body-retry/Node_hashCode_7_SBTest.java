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
        // ---------- Scenario 1: all fields null ----------
        // Node constructor allows null type and null payload.
        Node nodeAllNull = new Node(null, null);
        // defaultPart and next are also null by default.
        int expectedAllNull = 0; // each step adds 0, result stays 0
        assertEquals("hashCode should be 0 when all fields are null",
                expectedAllNull, nodeAllNull.hashCode());

        // ---------- Scenario 2: mixed null / non‑null fields ----------
        // Helper to set the private 'next' field via reflection
        java.util.function.BiConsumer<Node, Node> setNext = (target, value) -> {
            try {
                Field f = Node.class.getDeclaredField("next");
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // defaultPart node (type null, payload non‑null)
        Node defaultPart = new Node(null, "defaultPayload");

        // next node (type null, payload non‑null)
        Node next = new Node(null, "nextPayload");

        // Main node with non‑null type, payload and defaultPart
        Node node = new Node(Node.Type.LITERAL, "mainPayload", defaultPart);
        // set the 'next' reference
        setNext.accept(node, next);

        // Compute expected hashCode using the same algorithm as Node#hashCode()
        int result = (node.type != null ? node.type.hashCode() : 0);
        result = 31 * result + (node.payload != null ? node.payload.hashCode() : 0);
        result = 31 * result + (node.defaultPart != null ? node.defaultPart.hashCode() : 0);
        result = 31 * result + (node.next != null ? node.next.hashCode() : 0);
        int expectedMixed = result;

        assertEquals("hashCode should match manual calculation with mixed fields",
                expectedMixed, node.hashCode());

        // ---------- Scenario 3: change one field and ensure hashCode changes ----------
        // Create a new node that differs only in the payload field.
        Node nodeChanged = new Node(Node.Type.LITERAL, "differentPayload", defaultPart);
        setNext.accept(nodeChanged, next);

        int changedResult = (nodeChanged.type != null ? nodeChanged.type.hashCode() : 0);
        changedResult = 31 * changedResult + (nodeChanged.payload != null ? nodeChanged.payload.hashCode() : 0);
        changedResult = 31 * changedResult + (nodeChanged.defaultPart != null ? nodeChanged.defaultPart.hashCode() : 0);
        changedResult = 31 * changedResult + (nodeChanged.next != null ? nodeChanged.next.hashCode() : 0);

        assertNotEquals("hashCode should change when a field changes",
                expectedMixed, nodeChanged.hashCode());
        assertEquals("hashCode after payload change should match recomputed value",
                changedResult, nodeChanged.hashCode());
    }
}
