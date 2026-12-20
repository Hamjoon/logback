package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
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
        // Build a small node tree
        Node root = new Node(Node.COMPOSITE_KEY, "root");
        Node child1 = new Node(Node.SIMPLE_KEY, "child1");
        Node child2 = new Node(Node.LITERAL, "child2");
        root.addChild(child1);
        root.addChild(child2);

        // Capture System.out
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(baos));
            root.dump();               // the method under test
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString();

        // Verify that the dump contains the values of all nodes in the tree
        assertThat(output, Matchers.containsString("root"));
        assertThat(output, Matchers.containsString("child1"));
        assertThat(output, Matchers.containsString("child2"));
    }
}
