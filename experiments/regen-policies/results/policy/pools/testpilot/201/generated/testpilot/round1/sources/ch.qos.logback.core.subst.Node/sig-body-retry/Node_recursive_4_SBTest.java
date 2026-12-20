package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Node#recursive(Node, StringBuilder)}.
 */
public class Node_recursive_4_SBTest {

    @Test
    public void testRecursive() {
        // ----- build a three‑node linked list -----
        Node n1 = Mockito.mock(Node.class);
        Node n2 = Mockito.mock(Node.class);
        Node n3 = Mockito.mock(Node.class);

        // stub toString() for each node
        Mockito.when(n1.toString()).thenReturn("node1");
        Mockito.when(n2.toString()).thenReturn("node2");
        Mockito.when(n3.toString()).thenReturn("node3");

        // link the nodes (package‑private field, accessible because test is in the same package)
        n1.next = n2;
        n2.next = n3;
        n3.next = null;

        // ----- invoke recursive on the head of the list -----
        StringBuilder sb = new StringBuilder();
        // recursive is an instance method, so invoke it on any Node instance (here n1)
        n1.recursive(n1, sb);
        String expected = "node1 --> node2 --> node3 --> null ";
        assertEquals("The recursive method should walk the list and format it correctly",
                     expected, sb.toString());

        // ----- also verify behaviour when the starting node is null -----
        StringBuilder sbNull = new StringBuilder();
        // call the instance method with a null starting node
        n1.recursive(null, sbNull);
        assertEquals("When the supplied node is null the method should only append \"null \"",
                     "null ", sbNull.toString());
    }
}
