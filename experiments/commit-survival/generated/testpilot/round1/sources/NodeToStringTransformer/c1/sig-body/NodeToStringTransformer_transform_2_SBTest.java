package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link NodeToStringTransformer#transform()} method.
 */
public class NodeToStringTransformer_transform_2_SBTest {

    @Test
    public void testTransform() throws ScanException {
        // Create a simple literal node whose value we expect to be returned unchanged.
        Node literalNode = new Node(Node.Type.LITERAL, "hello world");

        // The transformer needs a PropertyContainer, but for a literal node it is never consulted.
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);

        // Instantiate the transformer with the node and the mocked container.
        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode, mockPropertyContainer);

        // Execute the transformation.
        String result = transformer.transform();

        // Verify that the result matches the literal value.
        assertEquals("hello world", result);
    }
}
