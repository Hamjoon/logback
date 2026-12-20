package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.classic.spi.ILoggingEvent;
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
     */
    private static class DummyNode extends Node {
        @Override
        public void evaluate(StringBuilder sb, ILoggingEvent event) {
            // No‑op – dump() does not depend on evaluation logic.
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
