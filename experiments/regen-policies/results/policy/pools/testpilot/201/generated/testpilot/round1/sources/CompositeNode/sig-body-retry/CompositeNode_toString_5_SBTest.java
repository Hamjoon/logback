package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class CompositeNode_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // CompositeNode requires a name argument; any non‑null string is acceptable for the test.
        CompositeNode node = new CompositeNode("test");

        // 1) When childNode is null the string should indicate “no child”.
        String resultNoChild = node.toString();
        assertEquals("CompositeNode(no child)", resultNoChild);

        // 2) When a child node is present, its toString() value should appear inside the parentheses.
        Node childMock = Mockito.mock(Node.class);
        Mockito.when(childMock.toString()).thenReturn("MockChild");

        // Use reflection to inject the mock into the private 'childNode' field.
        Field childField = CompositeNode.class.getDeclaredField("childNode");
        childField.setAccessible(true);
        childField.set(node, childMock);

        // Now toString() should reflect the injected child.
        String resultWithChild = node.toString();
        assertEquals("CompositeNode(MockChild)", resultWithChild);
    }
}
