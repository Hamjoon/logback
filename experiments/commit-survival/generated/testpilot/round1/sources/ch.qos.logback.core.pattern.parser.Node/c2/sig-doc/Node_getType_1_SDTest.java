package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.NodeVisitor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_SDTest {

    @Test
    public void testGetType() {
        final int expectedType = 123;
        // Create an anonymous concrete subclass of the abstract Node class.
        Node node = new Node(expectedType) {
            @Override
            public void accept(NodeVisitor visitor) {
                // No‑op for testing purposes.
            }
        };
        assertEquals("Node#getType() should return the type supplied to the constructor",
                     expectedType, node.getType());
    }
}
