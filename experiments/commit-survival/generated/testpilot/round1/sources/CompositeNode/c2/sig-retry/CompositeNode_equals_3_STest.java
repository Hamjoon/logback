package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompositeNode#equals(Object)}.
 *
 * The original test used {@code LiteralNode}, which is not available in the
 * current version of Logback.  Instead we use {@code CompositeNode} itself as a
 * simple leaf node (it can be added as a child because {@code addChild} accepts
 * a {@code Node}).  The constructor of {@code CompositeNode} now requires a
 * {@code String} name, so we provide appropriate names for the root and leaf
 * nodes.
 */
public class CompositeNode_equals_3_STest {

    @Test
    public void testEquals() {
        // same instance – should be true
        CompositeNode nodeA = new CompositeNode("");
        assertThat(nodeA.equals(nodeA), is(true));

        // null – should be false
        assertThat(nodeA.equals(null), is(false));

        // different class – should be false
        assertThat(nodeA.equals("some string"), is(false));

        // two empty CompositeNode instances – should be true
        CompositeNode nodeB = new CompositeNode("");
        assertThat(nodeA.equals(nodeB), is(true));

        // add identical child to both – should stay true
        CompositeNode child1 = new CompositeNode("text");
        CompositeNode child2 = new CompositeNode("text");
        nodeA.addChild(child1);
        nodeB.addChild(child2);
        assertThat(nodeA.equals(nodeB), is(true));

        // add a different child to a third node – should be false
        CompositeNode nodeC = new CompositeNode("");
        nodeC.addChild(new CompositeNode("different"));
        assertThat(nodeA.equals(nodeC), is(false));

        // modify one node's children order – should be false if order matters
        CompositeNode nodeD = new CompositeNode("");
        nodeD.addChild(new CompositeNode("text"));
        nodeD.addChild(new CompositeNode("extra"));

        CompositeNode nodeE = new CompositeNode("");
        nodeE.addChild(new CompositeNode("extra"));
        nodeE.addChild(new CompositeNode("text"));

        // depending on implementation order may affect equality; we assert they are not equal
        assertThat(nodeD.equals(nodeE), is(false));
    }
}
