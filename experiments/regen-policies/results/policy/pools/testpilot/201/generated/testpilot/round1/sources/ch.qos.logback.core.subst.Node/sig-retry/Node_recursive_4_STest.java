package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests the {@link Node#recursive(Node, StringBuilder)} method.
 * <p>
 * The original test used Mockito to stub the {@code appendTo} method, but the
 * {@code Node} class in this project does not expose such a method for stubbing.
 * Instead we create concrete {@code Node} subclasses that implement {@code appendTo}
 * directly, link them together and verify that the recursive traversal produces the
 * expected concatenated output.
 * </p>
 */
public class Node_recursive_4_STest {

    @Test
    public void testRecursive() {
        // Create three concrete Node instances that append distinct markers
        Node node1 = new Node() {
            @Override
            public void appendTo(StringBuilder sb) {
                sb.append("A");
            }
        };
        Node node2 = new Node() {
            @Override
            public void appendTo(StringBuilder sb) {
                sb.append("B");
            }
        };
        Node node3 = new Node() {
            @Override
            public void appendTo(StringBuilder sb) {
                sb.append("C");
            }
        };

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
