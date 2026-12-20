package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link NodeToStringTransformer#transform()}.
 */
public class NodeToStringTransformer_transform_2_STest {

    @Test
    public void testTransform() throws ScanException {
        // Build a simple node tree: "Hello " + ${NAME} + "!"
        Node root = new Node(Node.Type.LITERAL, "Hello ");
        Node varNode = new Node(Node.Type.VARIABLE, "NAME");
        Node exclNode = new Node(Node.Type.LITERAL, "!");

        // Assemble the tree
        root.addChild(varNode);
        root.addChild(exclNode);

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
