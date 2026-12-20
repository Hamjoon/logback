package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.NodeToStringTransformer;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NodeToStringTransformer_transform_2_STest {

    @Test
    public void testTransform() throws ScanException {
        // Arrange: a simple literal node whose value should be returned unchanged.
        Node literalNode = new Node(Node.Type.LITERAL, "simple");

        // PropertyContainer is not consulted for a pure literal, so a mock is sufficient.
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);

        // Act: create the transformer and invoke transform().
        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode, propertyContainer);
        String result = transformer.transform();

        // Assert: the result must equal the literal value.
        assertEquals("simple", result);
    }
}
