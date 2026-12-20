package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class NodeToStringTransformer_transform_2_STest {

    @Test
    public void testTransform() throws ScanException {
        // Mock a PropertyContainer that returns a value for a known variable
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(propertyContainer.getProperty("name")).thenReturn("World");

        // Build a simple node tree: "Hello " + ${name} + "!"
        Node root = new Node(Node.Type.LITERAL, "Hello ");
        Node varNode = new Node(Node.Type.VARIABLE, "name");
        Node suffix = new Node(Node.Type.LITERAL, "!");

        // The Node class in Logback uses the add(Node) method to attach children
        root.add(varNode);
        root.add(suffix);

        // Create the transformer with the node tree
        NodeToStringTransformer transformer = new NodeToStringTransformer(root);

        // Perform the transformation, supplying the mocked PropertyContainer
        String result = transformer.transform(propertyContainer);

        // Verify that the variable was substituted correctly
        assertEquals("Hello World!", result);
    }
}
