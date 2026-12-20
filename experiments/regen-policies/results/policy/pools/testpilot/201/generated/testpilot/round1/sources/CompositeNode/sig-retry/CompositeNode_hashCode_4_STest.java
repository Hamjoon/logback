package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link CompositeNode#hashCode()}.
 *
 * The original test failed because {@link CompositeNode} does not have a public
 * no‑arg constructor nor a public {@code addChild} method.  In the real Logback
 * source the class requires a name in its constructor and the method that
 * mutates the children list is protected.  To keep the test simple we create a
 * small concrete subclass that exposes a public {@code add} method delegating
 * to the protected {@code addChild} implementation.
 */
public class CompositeNode_hashCode_4_STest {

    /** Simple concrete subclass that makes the protected API usable in the test. */
    private static final class TestCompositeNode extends CompositeNode {
        TestCompositeNode(String name) {
            super(name);
        }

        /** Expose the protected {@code addChild} method. */
        public void add(Node child) {
            super.addChild(child);
        }
    }

    @Test
    public void testHashCode() {
        // Two CompositeNode instances with identical structure and the same name
        TestCompositeNode node1 = new TestCompositeNode("root");
        TestCompositeNode node2 = new TestCompositeNode("root");

        // Mock child nodes – give them the same hashCode value
        Node childA = Mockito.mock(Node.class);
        Node childB = Mockito.mock(Node.class);
        Mockito.when(childA.hashCode()).thenReturn(42);
        Mockito.when(childB.hashCode()).thenReturn(42);

        node1.add(childA);
        node2.add(childB);

        // Hash codes must be equal for structurally equal CompositeNode objects
        assertEquals(node1.hashCode(), node2.hashCode());

        // Hash code must be consistent across multiple invocations
        int first = node1.hashCode();
        int second = node1.hashCode();
        assertEquals(first, second);

        // A different child (different hashCode) should lead to a different CompositeNode hashCode
        Node childC = Mockito.mock(Node.class);
        Mockito.when(childC.hashCode()).thenReturn(99);
        TestCompositeNode node3 = new TestCompositeNode("root");
        node3.add(childC);

        assertThat(node3.hashCode(), Matchers.not(Matchers.equalTo(node1.hashCode())));
    }
}
