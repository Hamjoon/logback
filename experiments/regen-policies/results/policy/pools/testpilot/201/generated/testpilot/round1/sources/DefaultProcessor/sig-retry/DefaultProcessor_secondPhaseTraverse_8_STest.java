package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelFilter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link DefaultProcessor#secondPhaseTraverse(Model, ModelFilter)}.
 * The test builds a tiny model tree (root + one child) using mocks and uses a
 * filter that accepts every model. The expected result is that the traversal
 * processes both the root and the child, therefore the returned count should be 2.
 */
public class DefaultProcessor_secondPhaseTraverse_8_STest {

    @Test
    public void testSecondPhaseTraverse() {
        // Arrange ------------------------------------------------------------
        // Mock the required Logback infrastructure
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // DefaultProcessor needs a Context and a ModelInterpretationContext
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // Build a simple model tree using mocks: root -> child
        Model root = Mockito.mock(Model.class);
        Model child = Mockito.mock(Model.class);

        // root has one child, child has none
        List<Model> rootChildren = Collections.singletonList(child);
        List<Model> childChildren = Collections.emptyList();

        Mockito.when(root.getModelChildren()).thenReturn(rootChildren);
        Mockito.when(child.getModelChildren()).thenReturn(childChildren);

        // ModelFilter that accepts every model (returns NEUTRAL)
        ModelFilter acceptAllFilter = model -> FilterReply.NEUTRAL;

        // Act ----------------------------------------------------------------
        int processedCount = processor.secondPhaseTraverse(root, acceptAllFilter);

        // Assert -------------------------------------------------------------
        assertEquals("The secondPhaseTraverse should process exactly two models (root + child).",
                     2, processedCount);
    }
}
