package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CompositeNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Create two CompositeNode instances with identical child structure
        CompositeNode node1 = new CompositeNode();
        CompositeNode node2 = new CompositeNode();

        // Mock child nodes – give them the same hashCode value
        Node childA = Mockito.mock(Node.class);
        Node childB = Mockito.mock(Node.class);
        Mockito.when(childA.hashCode()).thenReturn(42);
        Mockito.when(childB.hashCode()).thenReturn(42);

        node1.addChild(childA);
        node2.addChild(childB);

        // Hash codes must be equal for structurally equal CompositeNode objects
        assertEquals(node1.hashCode(), node2.hashCode());

        // Hash code must be consistent across multiple invocations
        int first = node1.hashCode();
        int second = node1.hashCode();
        assertEquals(first, second);

        // A different child (different hashCode) should lead to a different CompositeNode hashCode
        Node childC = Mockito.mock(Node.class);
        Mockito.when(childC.hashCode()).thenReturn(99);
        CompositeNode node3 = new CompositeNode();
        node3.addChild(childC);

        assertThat(node3.hashCode(), Matchers.not(Matchers.equalTo(node1.hashCode())));
    }
}
