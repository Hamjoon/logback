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
        // -----------------------------------------------------------------
        // 1) CompositeNode with a non‑null child node
        // -----------------------------------------------------------------
        // CompositeNode does not have a no‑arg constructor; it requires a String.
        CompositeNode composite = new CompositeNode("dummy"); // any non‑null argument

        // mock a generic Node (the concrete type is irrelevant for toString)
        Node mockChild = Mockito.mock(Node.class);
        Mockito.when(mockChild.toString()).thenReturn("MockChild");

        // inject the mock into the private 'childNode' field
        Field childField = CompositeNode.class.getDeclaredField("childNode");
        childField.setAccessible(true);
        childField.set(composite, mockChild);

        // ensure the 'next' reference is null so printNext() contributes nothing
        Field nextField = CompositeNode.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(composite, null);

        String withChild = composite.toString();
        assertEquals("CompositeNode(MockChild)", withChild);

        // -----------------------------------------------------------------
        // 2) CompositeNode with a null child node
        // -----------------------------------------------------------------
        childField.set(composite, null);   // remove the child

        String withoutChild = composite.toString();
        assertEquals("CompositeNode(no child)", withoutChild);
    }
}
