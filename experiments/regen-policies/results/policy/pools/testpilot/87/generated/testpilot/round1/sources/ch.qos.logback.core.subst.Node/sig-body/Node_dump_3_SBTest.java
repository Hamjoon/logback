package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link Node#dump()} method.
 */
public class Node_dump_3_SBTest {

    @Test
    public void testDump() throws Exception {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            // Create two Node instances via reflection (Node has a no‑arg constructor)
            Class<Node> nodeClass = Node.class;
            Node rawNode1 = nodeClass.getDeclaredConstructor().newInstance();
            Node rawNode2 = nodeClass.getDeclaredConstructor().newInstance();

            // Spy on the nodes so we can control toString()
            Node node1 = Mockito.spy(rawNode1);
            Node node2 = Mockito.spy(rawNode2);
            Mockito.doReturn("first").when(node1).toString();
            Mockito.doReturn("second").when(node2).toString();

            // Set the private 'next' field to link the nodes
            Field nextField = nodeClass.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(node1, node2);
            nextField.set(node2, null);

            // Invoke dump()
            node1.dump();

            // Verify the printed output
            String expected = "first -> second ->  null";
            assertEquals(expected, captured.toString());
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }
    }
}
