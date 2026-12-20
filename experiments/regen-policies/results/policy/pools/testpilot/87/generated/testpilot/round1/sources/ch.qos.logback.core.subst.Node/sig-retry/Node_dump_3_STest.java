package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link Node#dump()}.
 */
public class Node_dump_3_STest {

    @Test
    public void testDump() {
        // Create a minimal concrete Node implementation.
        // The concrete subclass must invoke a suitable super‑constructor.
        Node node = new Node(Node.Type.LITERAL, null) {
            @Override
            public void evaluate(StringBuilder sb, int i) {
                // No‑op – we only need a concrete instance to invoke dump().
            }
        };

        // Capture System.out produced by dump().
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try {
            node.dump();               // the method under test
        } finally {
            System.setOut(originalOut); // restore original System.out
        }

        String output = captured.toString().trim();

        // The dump should produce a non‑empty string that mentions the node class.
        assertFalse("dump() produced no output", output.isEmpty());
        assertThat("dump() output should contain the concrete class name",
                output, Matchers.containsString(node.getClass().getSimpleName()));
    }
}
