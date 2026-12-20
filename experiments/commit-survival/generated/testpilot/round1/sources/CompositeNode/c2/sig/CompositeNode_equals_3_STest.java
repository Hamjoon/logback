package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompositeNode#equals(Object)}.
 */
public class CompositeNode_equals_3_STest {

    @Test
    public void testEquals() {
        // same instance – should be true
        CompositeNode nodeA = new CompositeNode();
        assertThat(nodeA.equals(nodeA), is(true));

        // null – should be false
        assertThat(nodeA.equals(null), is(false));

        // different class – should be false
        assertThat(nodeA.equals("some string"), is(false));

        // two empty CompositeNode instances – should be true
        CompositeNode nodeB = new CompositeNode();
        assertThat(nodeA.equals(nodeB), is(true));

        // add identical child to both – should stay true
        LiteralNode child1 = new LiteralNode("text");
        LiteralNode child2 = new LiteralNode("text");
        nodeA.addChild(child1);
        nodeB.addChild(child2);
        assertThat(nodeA.equals(nodeB), is(true));

        // add a different child to a third node – should be false
        CompositeNode nodeC = new CompositeNode();
        nodeC.addChild(new LiteralNode("different"));
        assertThat(nodeA.equals(nodeC), is(false));

        // modify one node's children order – should be false if order matters
        CompositeNode nodeD = new CompositeNode();
        nodeD.addChild(new LiteralNode("text"));
        nodeD.addChild(new LiteralNode("extra"));
        CompositeNode nodeE = new CompositeNode();
        nodeE.addChild(new LiteralNode("extra"));
        nodeE.addChild(new LiteralNode("text"));
        // depending on implementation order may affect equality; we assert they are not equal
        assertThat(nodeD.equals(nodeE), is(false));
    }
}
