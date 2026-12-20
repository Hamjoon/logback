package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

/**
 * Tests {@link NodeToStringTransformer#transform()}.
 */
public class NodeToStringTransformer_transform_2_SBTest {

    @Test
    public void testTransform() throws ScanException {
        // Arrange – a simple literal node that should be rendered unchanged.
        Node literalNode = Mockito.mock(Node.class);
        Mockito.when(literalNode.getType()).thenReturn(Node.Type.LITERAL);
        Mockito.when(literalNode.getValue()).thenReturn("hello world");
        Mockito.when(literalNode.getChildren()).thenReturn(Collections.emptyList());

        // PropertyContainer is not used for a literal node, but the transformer requires it.
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);

        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode, mockContainer);

        // Act
        String result = transformer.transform();

        // Assert
        assertEquals("hello world", result);
    }
}
