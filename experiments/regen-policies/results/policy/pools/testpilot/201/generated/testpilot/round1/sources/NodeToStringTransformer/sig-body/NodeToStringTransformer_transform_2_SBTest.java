package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@link NodeToStringTransformer#transform()} method.
 *
 * The test builds a very small {@link Node} tree consisting of a single
 * {@code LITERAL} node and verifies that the transformer returns the literal
 * value unchanged.  The {@link PropertyContainer} is mocked because the
 * literal node does not require any property look‑ups.
 */
public class NodeToStringTransformer_transform_2_SBTest {

    @Test
    public void testTransform() throws ScanException {
        // Arrange ------------------------------------------------------------
        // a single literal node containing the text "hello‑world"
        Node literalNode = new Node(Node.Type.LITERAL, "hello-world");

        // mock a PropertyContainer – it will never be consulted for a literal node
        PropertyContainer mockContainer = Mockito.mock(PropertyContainer.class);
        Mockito.when(mockContainer.getProperty(Mockito.anyString()))
               .thenReturn(null); // default behaviour

        // create the transformer under test
        NodeToStringTransformer transformer = new NodeToStringTransformer(literalNode, mockContainer);

        // Act ----------------------------------------------------------------
        String result = transformer.transform();

        // Assert -------------------------------------------------------------
        assertThat("The transformer should return the literal value unchanged",
                result, is("hello-world"));
    }
}
