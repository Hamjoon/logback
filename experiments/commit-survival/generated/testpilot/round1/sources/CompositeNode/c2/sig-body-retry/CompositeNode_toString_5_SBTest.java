package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link CompositeNode#toString()}.
 */
public class CompositeNode_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // ---------- scenario 1: node has a child and a next node ----------
        // create mocks for child and next nodes
        Node childMock = Mockito.mock(Node.class);
        Mockito.when(childMock.toString()).thenReturn("Child");
        Node nextMock = Mockito.mock(Node.class);
        Mockito.when(nextMock.toString()).thenReturn("Next");

        // instantiate the CompositeNode under test (constructor requires a String argument)
        CompositeNode nodeWithChild = new CompositeNode("");

        // inject the mocked childNode
        Field childField = CompositeNode.class.getDeclaredField("childNode");
        childField.setAccessible(true);
        childField.set(nodeWithChild, childMock);

        // inject the mocked next node (used by printNext())
        Field nextField = CompositeNode.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(nodeWithChild, nextMock);

        // verify the string representation
        String resultWithChild = nodeWithChild.toString();
        assertEquals("CompositeNode(Child)Next", resultWithChild);

        // ---------- scenario 2: node has no child and no next ----------
        CompositeNode nodeWithoutChild = new CompositeNode(""); // defaults to null child & next
        String resultWithoutChild = nodeWithoutChild.toString();
        assertEquals("CompositeNode(no child)", resultWithoutChild);
    }
}
