package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link Node#printNext()}.
 *
 * The original test failed because {@link Node} does not have a no‑arg constructor.
 * In Logback the concrete {@code Node} class provides the following constructors:
 *
 * <pre>
 *   Node(int type)
 *   Node(int type, Object value)
 * </pre>
 *
 * For the purpose of this test any integer token type is sufficient, therefore we
 * instantiate the nodes with {@code new Node(0)}.
 */
public class Node_printNext_7_SBTest {

    @Test
    public void testPrintNext() throws Exception {
        // 1️⃣ Create a Node instance using a valid constructor.
        Node node = new Node(0);

        // When the 'next' field is null, printNext() must return an empty string.
        assertEquals("When next is null, printNext() should return empty string",
                     "", node.printNext());

        // 2️⃣ Prepare a second Node whose toString() is predictable.
        Node nextNode = new Node(0) {
            @Override
            public String toString() {
                return "NextNode";
            }
        };

        // Use reflection to inject the 'next' reference (the field is package‑private).
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(node, nextNode);

        // When the 'next' field is non‑null, printNext() must prepend " -> ".
        assertEquals("When next is set, printNext() should prepend arrow and node string",
                     " -> NextNode", node.printNext());
    }
}
