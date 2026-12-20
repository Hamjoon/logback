package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class NodeToStringTransformer_transform_2_SBTest {

    @Test
    public void testTransform() throws ScanException {
        // Mock a PropertyContainer – it is not used for plain literals.
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);

        // Build a simple literal node. No children are needed for this test.
        Node root = new Node(Node.Type.LITERAL, "helloWorld");

        // Create the transformer with the node tree and the mocked PropertyContainer.
        // Note: the constructor expects the root node first, then the PropertyContainer.
        NodeToStringTransformer transformer = new NodeToStringTransformer(root, propertyContainer);

        // Execute the transformation.
        String result = transformer.transform();

        // Verify that the result matches the expected literal value.
        assertEquals("helloWorld", result);
    }
}
