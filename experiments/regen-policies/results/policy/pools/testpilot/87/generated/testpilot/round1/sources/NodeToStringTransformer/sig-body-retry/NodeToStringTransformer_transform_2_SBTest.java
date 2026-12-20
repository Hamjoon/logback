package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests {@link NodeToStringTransformer#transform()}.
 */
public class NodeToStringTransformer_transform_2_SBTest {

    @Test
    public void testTransform() throws ScanException {
        // Arrange – a simple literal node that should be rendered unchanged.
        // Use a real {@link Node} instance instead of a mock because the
        // {@code Node} class does not expose the getter methods that were
        // previously stubbed on the mock.
        Node literalNode = new Node(Node.Type.LITERAL, "hello world");

        // PropertyContainer is not used for a literal node, but the transformer
        // requires it.
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);

        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode, mockContainer);

        // Act
        String result = transformer.transform();

        // Assert
        assertEquals("hello world", result);
    }
}
