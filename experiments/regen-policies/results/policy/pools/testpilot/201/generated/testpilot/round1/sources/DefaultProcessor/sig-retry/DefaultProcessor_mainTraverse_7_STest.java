package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;

/**
 * Tests for {@link DefaultProcessor#mainTraverse(Model, ModelFilter)}.
 */
public class DefaultProcessor_mainTraverse_7_STest {

    /**
     * Simple subclass exposing the protected {@code mainTraverse} method.
     */
    private static class TestProcessor extends DefaultProcessor {
        TestProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        int invokeMainTraverse(Model model, ModelFilter filter) {
            return super.mainTraverse(model, filter);
        }
    }

    @Test
    public void testMainTraverse() {
        // ----- arrange -------------------------------------------------------
        // Create a simple model hierarchy: root -> child
        NamedComponentModel root = new NamedComponentModel();
        NamedComponentModel child = new NamedComponentModel();

        // Build the hierarchy
        root.addChild(child);               // root's children list now contains child
        // child has no children by default

        // Mock a filter that accepts every model it sees
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.decide(root)).thenReturn(FilterReply.ACCEPT);
        Mockito.when(filter.decide(child)).thenReturn(FilterReply.ACCEPT);

        // Mock the required constructor arguments for DefaultProcessor
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Create the processor under test
        TestProcessor processor = new TestProcessor(context, mic);

        // ----- act -----------------------------------------------------------
        int visitedCount = processor.invokeMainTraverse(root, filter);

        // ----- assert --------------------------------------------------------
        // Both root and child should have been visited, therefore count = 2
        assertEquals("The traversal should visit both root and child nodes", 2, visitedCount);
    }
}
