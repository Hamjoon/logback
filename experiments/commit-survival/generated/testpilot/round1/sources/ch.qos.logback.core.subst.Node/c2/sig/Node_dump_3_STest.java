package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Test for {@link Node#dump()}.
 */
public class Node_dump_3_STest {

    @Test
    public void testDump() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Create a simple concrete Node implementation
            LiteralNode node = new LiteralNode("sample");

            // Invoke the method under test
            node.dump();

            // Get the printed output
            String output = baos.toString().trim();

            // Verify that the dump contains the expected class name and value
            assertThat(output, Matchers.containsString("LiteralNode"));
            assertThat(output, Matchers.containsString("sample"));
        } finally {
            // Restore original System.out to avoid side‑effects for other tests
            System.setOut(originalOut);
        }
    }
}
