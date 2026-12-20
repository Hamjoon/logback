package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Node_printNext_7_SBTest {

    @Test
    public void testPrintNext() throws Exception {
        // Create a Node instance – the class is concrete in Logback.
        Node node = new Node();

        // 1️⃣ When the 'next' field is null, printNext() must return an empty string.
        assertEquals("When next is null, printNext() should return empty string",
                     "", node.printNext());

        // 2️⃣ Prepare a second Node whose toString() is predictable.
        Node nextNode = new Node() {
            @Override
            public String toString() {
                return "NextNode";
            }
        };

        // Use reflection to inject the 'next' reference (the field is package‑private).
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(node, nextNode);

        // 2️⃣ When the 'next' field is non‑null, printNext() must prepend " -> ".
        assertEquals("When next is set, printNext() should prepend arrow and node string",
                     " -> NextNode", node.printNext());
    }
}
