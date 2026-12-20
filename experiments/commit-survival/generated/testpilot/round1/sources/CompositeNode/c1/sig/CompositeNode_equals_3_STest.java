package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompositeNode_equals_3_STest {

    @Test
    public void testEquals() {
        // Two empty CompositeNode instances should be equal
        CompositeNode node1 = new CompositeNode();
        CompositeNode node2 = new CompositeNode();
        assertTrue(node1.equals(node2));
        assertTrue(node2.equals(node1));

        // Adding identical children should keep them equal
        node1.addChild(new LiteralNode("test"));
        node2.addChild(new LiteralNode("test"));
        assertTrue(node1.equals(node2));
        assertTrue(node2.equals(node1));

        // Different child content should make them unequal
        CompositeNode node3 = new CompositeNode();
        node3.addChild(new LiteralNode("different"));
        assertFalse(node1.equals(node3));
        assertFalse(node3.equals(node1));

        // Equality with null must be false
        assertFalse(node1.equals(null));

        // Equality with an object of another type must be false
        assertFalse(node1.equals("some string"));
    }
}
