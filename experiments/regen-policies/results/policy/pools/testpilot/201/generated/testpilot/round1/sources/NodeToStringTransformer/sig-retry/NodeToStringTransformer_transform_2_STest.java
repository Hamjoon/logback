package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link NodeToStringTransformer#transform()}.
 */
public class NodeToStringTransformer_transform_2_STest {

    @Test
    public void testTransform() throws Exception {
        // Build a simple node tree: "Hello " + ${NAME} + "!"
        Node root = new Node(Node.Type.LITERAL, "Hello ");
        Node varNode = new Node(Node.Type.VARIABLE, "NAME");
        Node exclNode = new Node(Node.Type.LITERAL, "!");

        // The current stub of {@link Node} does not expose an addChild method.
        // Use reflection to inject the children list directly.
        Field childrenField = Node.class.getDeclaredField("children");
        childrenField.setAccessible(true);
        List<Node> children = new ArrayList<>();
        children.add(varNode);
        children.add(exclNode);
        childrenField.set(root, children);

        // Mock a PropertyContainer that resolves ${NAME} -> "World"
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(propertyContainer.getProperty("NAME")).thenReturn("World");

        // Create the transformer and perform the transformation
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, propertyContainer);
        String result = transformer.transform();

        // Verify the expected output
        assertEquals("Hello World!", result);
    }
}
