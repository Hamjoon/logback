package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link NodeToStringTransformer#transform()}.
 */
public class NodeToStringTransformer_transform_2_STest {

    @Test
    public void testTransform() throws ScanException {
        // Create a mock Node that represents a simple literal.
        Node literalNode = Mockito.mock(Node.class);
        Mockito.when(literalNode.getType()).thenReturn(Node.Type.LITERAL);
        Mockito.when(literalNode.getValue()).thenReturn("Hello, Logback!");
        Mockito.when(literalNode.getChildren()).thenReturn(Collections.emptyList());

        // Build the transformer with the mocked node.
        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode);

        // The transform() method should return the literal value unchanged.
        String result = transformer.transform();

        assertEquals("Hello, Logback!", result);
    }
}
