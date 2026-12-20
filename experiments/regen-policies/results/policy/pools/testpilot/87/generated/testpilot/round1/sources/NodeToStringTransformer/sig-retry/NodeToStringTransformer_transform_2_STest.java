package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link NodeToStringTransformer#transform()}.
 */
public class NodeToStringTransformer_transform_2_STest {

    @Test
    public void testTransform() throws ScanException {
        // Create a real Node that represents a simple literal.
        Node literalNode = new Node(Node.Type.LITERAL, "Hello, Logback!", Collections.emptyList());

        // Build the transformer with the node. The additional PropertyContainer arguments
        // are not needed for this simple case, so we pass {@code null}.
        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode, null);

        // The transform() method should return the literal value unchanged.
        String result = transformer.transform();

        assertEquals("Hello, Logback!", result);
    }
}
