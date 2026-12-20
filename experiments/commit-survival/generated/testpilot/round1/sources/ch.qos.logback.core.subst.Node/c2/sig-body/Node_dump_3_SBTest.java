package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link Node#dump()} method.
 */
public class Node_dump_3_SBTest {

    @Test
    public void testDump() throws Exception {
        // Create two concrete Node instances via anonymous subclasses
        Node node1 = new Node() {
            @Override
            public String toString() {
                return "A";
            }
        };
        Node node2 = new Node() {
            @Override
            public String toString() {
                return "B";
            }
        };

        // Use reflection to set the protected 'next' field
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(node1, node2);
        nextField.set(node2, null);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Invoke dump()
            node1.dump();
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        // Expected output: "A -> B ->  null"
        String expected = "A -> B ->  null";
        String actual = baos.toString();

        assertEquals("The dump output should match the expected chain representation.", expected, actual);
    }
}
