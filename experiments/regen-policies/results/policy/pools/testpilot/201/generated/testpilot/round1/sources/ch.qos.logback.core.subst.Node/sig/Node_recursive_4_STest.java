package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public class Node_recursive_4_STest {

    @Test
    public void testRecursive() {
        // Create three Node instances that call the real implementation of recursive()
        Node node1 = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Node node2 = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Node node3 = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // Stub appendTo() so that each node appends a distinct marker
        Mockito.doAnswer((Answer<Void>) invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("A");
            return null;
        }).when(node1).appendTo(Mockito.any(StringBuilder.class));

        Mockito.doAnswer((Answer<Void>) invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("B");
            return null;
        }).when(node2).appendTo(Mockito.any(StringBuilder.class));

        Mockito.doAnswer((Answer<Void>) invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("C");
            return null;
        }).when(node3).appendTo(Mockito.any(StringBuilder.class));

        // Link the nodes together (node1 -> node2 -> node3)
        node1.setNext(node2);
        node2.setNext(node3);
        node3.setNext(null); // explicit, though default is null

        // Execute the recursive traversal starting from node1
        StringBuilder sb = new StringBuilder();
        node1.recursive(node1, sb);

        // Verify that the StringBuilder contains the concatenated markers in order
        assertThat(sb.toString(), is("ABC"));
    }
}
