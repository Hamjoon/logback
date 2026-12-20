package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Node#recursive(Node, StringBuilder)}.
 */
public class Node_recursive_4_STest {

    @Test
    public void testRecursive() {
        // ----- arrange -------------------------------------------------------
        // create real nodes (no mocking – the API does not expose getValue()/getChildren())
        Node child1 = new Node("c1");
        Node child2 = new Node("c2");
        Node root   = new Node("root");

        // build the tree
        root.getChildren().add(child1);
        root.getChildren().add(child2);

        // ----- act -----------------------------------------------------------
        StringBuilder sb = new StringBuilder();
        // invoke the method under test
        root.recursive(root, sb);

        // ----- assert --------------------------------------------------------
        // the values should be appended in depth‑first order
        assertEquals("rootc1c2", sb.toString());

        // also verify that a null node does not modify the builder
        StringBuilder sbNull = new StringBuilder();
        root.recursive(null, sbNull);
        assertEquals("", sbNull.toString());
    }
}
