package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link Node#recursive(Node, StringBuilder)}.
 */
public class Node_recursive_4_STest {

    @Test
    public void testRecursive() {
        // ----- arrange -------------------------------------------------------
        // create mock nodes
        Node child1 = Mockito.mock(Node.class);
        Node child2 = Mockito.mock(Node.class);
        Node root   = Mockito.mock(Node.class);

        // stub getValue() for each node
        Mockito.when(root.getValue()).thenReturn("root");
        Mockito.when(child1.getValue()).thenReturn("c1");
        Mockito.when(child2.getValue()).thenReturn("c2");

        // stub getChildren() – root has two children, leaves have none
        List<Node> rootChildren = Arrays.asList(child1, child2);
        Mockito.when(root.getChildren()).thenReturn(rootChildren);
        Mockito.when(child1.getChildren()).thenReturn(Collections.emptyList());
        Mockito.when(child2.getChildren()).thenReturn(Collections.emptyList());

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
