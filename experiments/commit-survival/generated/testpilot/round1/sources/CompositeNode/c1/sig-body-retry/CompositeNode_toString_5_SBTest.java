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
        // ---------- scenario 1: childNode is present ----------
        // CompositeNode requires a String argument (the pattern name)
        CompositeNode nodeWithChild = new CompositeNode("");

        // mock a child node whose toString() returns a known value
        Node mockChild = Mockito.mock(Node.class);
        Mockito.when(mockChild.toString()).thenReturn("MockChild");

        // inject the mock into the private field 'childNode'
        Field childField = CompositeNode.class.getDeclaredField("childNode");
        childField.setAccessible(true);
        childField.set(nodeWithChild, mockChild);

        // spy on the CompositeNode to stub printNext()
        CompositeNode spyWithChild = Mockito.spy(nodeWithChild);
        Mockito.doReturn("NEXT").when(spyWithChild).printNext();

        String resultWithChild = spyWithChild.toString();
        assertEquals("CompositeNode(MockChild)NEXT", resultWithChild);

        // ---------- scenario 2: childNode is null ----------
        CompositeNode nodeNoChild = new CompositeNode("");

        // spy to stub printNext() again
        CompositeNode spyNoChild = Mockito.spy(nodeNoChild);
        Mockito.doReturn("NEXT").when(spyNoChild).printNext();

        String resultNoChild = spyNoChild.toString();
        assertEquals("CompositeNode(no child)NEXT", resultNoChild);
    }
}
