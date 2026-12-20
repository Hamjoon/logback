package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#dump()}.
 */
public class Node_dump_3_SBTest {

    @Test
    public void testDump() throws Exception {
        // Save original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // ---- single node (next == null) ----
            Node single = new Node(Node.Type.LITERAL, null) {
                @Override
                public String toString() {
                    return "single";
                }
            };
            // invoke dump
            single.dump();
            String singleOutput = baos.toString();
            assertEquals("single ->  null", singleOutput);

            // reset buffer for next part
            baos.reset();

            // ---- chain of two nodes ----
            Node root = new Node(Node.Type.LITERAL, null) {
                @Override
                public String toString() {
                    return "root";
                }
            };
            Node child = new Node(Node.Type.LITERAL, null) {
                @Override
                public String toString() {
                    return "child";
                }
            };

            // Use reflection to set the private 'next' field of root to child
            Field nextField = Node.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(root, child);
            // Ensure child's next is null (default)

            // invoke dump on the chain
            root.dump();
            String chainOutput = baos.toString();
            assertEquals("root -> child ->  null", chainOutput);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
