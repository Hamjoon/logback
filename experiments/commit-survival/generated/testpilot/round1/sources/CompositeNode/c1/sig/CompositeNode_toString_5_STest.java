package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompositeNode_toString_5_STest {

    @Test
    public void testToString() {
        // Create a CompositeNode and add two literal children.
        CompositeNode composite = new CompositeNode(0);
        LiteralNode child1 = new LiteralNode(0, "hello");
        LiteralNode child2 = new LiteralNode(0, "world");
        composite.add(child1);
        composite.add(child2);

        // Invoke toString and verify it contains the expected substrings.
        String result = composite.toString();

        assertNotNull("CompositeNode.toString() should not return null", result);
        assertThat("CompositeNode.toString() should contain the text of its children",
                result,
                Matchers.allOf(
                        Matchers.containsString("hello"),
                        Matchers.containsString("world")
                ));
    }
}
