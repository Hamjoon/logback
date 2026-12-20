package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class NodeToStringTransformer_transform_2_SBTest {

    @Test
    public void testTransform() throws ScanException {
        // Mock a PropertyContainer – it is not used for plain literals.
        PropertyContainer propertyContainer = Mockito.mock(PropertyContainer.class);

        // Build a simple node tree: a root literal node with a child literal node.
        // The expected concatenated result is "helloWorld".
        Node root = new Node(Node.Type.LITERAL, "hello");
        Node child = new Node(Node.Type.LITERAL, "World");
        root.addChild(child);

        // Create the transformer with the mocked PropertyContainer and the node tree.
        NodeToStringTransformer transformer = new NodeToStringTransformer(propertyContainer, root);

        // Execute the transformation.
        String result = transformer.transform();

        // Verify that the concatenated string matches the expected output.
        assertEquals("helloWorld", result);
    }
}
