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

    /**
     * Minimal concrete {@link Node} implementation used only for exercising {@code dump()}.
     * The constructor arguments are chosen to match the current {@link Node} API.
     */
    private static class DummyNode extends Node {
        DummyNode() {
            // The {@code Node} class now requires a {@code Type} and a value (or children).
            // Using {@code Type.LITERAL} with a {@code null} value is sufficient for the test.
            super(Node.Type.LITERAL, null);
        }

        @Override
        public void evaluate(StringBuilder sb, Object event) {
            // No‑op – {@code dump()} does not depend on evaluation logic.
        }
    }

    @Test
    public void testDump() {
        // Capture System.out output produced by Node.dump()
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            Node node = new DummyNode();
            node.dump();                     // the method under test
            String output = baos.toString();

            // The dump should produce a non‑empty string containing the concrete class name.
            assertNotNull("dump() produced null output", output);
            assertThat("dump() output should contain the node class name",
                    output, Matchers.containsString(DummyNode.class.getSimpleName()));
        } finally {
            // Restore original System.out to avoid side effects on other tests.
            System.setOut(originalOut);
        }
    }
}
