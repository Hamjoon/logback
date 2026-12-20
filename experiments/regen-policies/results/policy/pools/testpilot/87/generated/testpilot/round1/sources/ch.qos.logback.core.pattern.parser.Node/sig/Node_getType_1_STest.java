package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_STest {

    @Test
    public void testGetType() {
        // Test a selection of the type constants defined in Node.
        Node literalNode = new Node(Node.LITERAL);
        assertEquals("Node type should be LITERAL", Node.LITERAL, literalNode.getType());

        Node converterNode = new Node(Node.CONVERTER);
        assertEquals("Node type should be CONVERTER", Node.CONVERTER, converterNode.getType());

        Node optionNode = new Node(Node.OPTION);
        assertEquals("Node type should be OPTION", Node.OPTION, optionNode.getType());

        Node compositeNode = new Node(Node.COMPOSITE);
        assertEquals("Node type should be COMPOSITE", Node.COMPOSITE, compositeNode.getType());

        Node eofNode = new Node(Node.EOF);
        assertEquals("Node type should be EOF", Node.EOF, eofNode.getType());
    }
}
