package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link DefaultProcessor#mainTraverse(Model, ModelFilter)}.
 */
public class DefaultProcessor_mainTraverse_7_STest {

    /**
     * Simple subclass exposing the protected {@code mainTraverse} method.
     */
    private static class TestProcessor extends DefaultProcessor {
        int invokeMainTraverse(Model model, ModelFilter filter) {
            return super.mainTraverse(model, filter);
        }
    }

    @Test
    public void testMainTraverse() {
        // ----- arrange -------------------------------------------------------
        // Mock the model hierarchy: root -> child
        Model root = Mockito.mock(Model.class);
        Model child = Mockito.mock(Model.class);

        // root has one child, child has no children
        Mockito.when(root.getChildren()).thenReturn(Collections.singletonList(child));
        Mockito.when(child.getChildren()).thenReturn(Collections.emptyList());

        // Mock a filter that accepts every model it sees
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.decide(root)).thenReturn(FilterReply.ACCEPT);
        Mockito.when(filter.decide(child)).thenReturn(FilterReply.ACCEPT);

        // Create the processor under test
        TestProcessor processor = new TestProcessor();

        // ----- act -----------------------------------------------------------
        int visitedCount = processor.invokeMainTraverse(root, filter);

        // ----- assert --------------------------------------------------------
        // Both root and child should have been visited, therefore count = 2
        assertEquals("The traversal should visit both root and child nodes", 2, visitedCount);
    }
}
