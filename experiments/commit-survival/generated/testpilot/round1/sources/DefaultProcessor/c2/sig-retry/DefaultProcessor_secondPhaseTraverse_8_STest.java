package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link DefaultProcessor#secondPhaseTraverse(Model, ModelFilter)}.
 */
public class DefaultProcessor_secondPhaseTraverse_8_STest {

    @Test
    public void testSecondPhaseTraverse() {
        // ----- Arrange -------------------------------------------------------
        // Mock a simple model tree: root -> child
        Model root = Mockito.mock(Model.class);
        Model child = Mockito.mock(Model.class);

        // root has one child, child has no children
        List<Model> rootChildren = Collections.singletonList(child);
        Mockito.when(root.getModelChildren()).thenReturn(rootChildren);
        Mockito.when(child.getModelChildren()).thenReturn(Collections.emptyList());

        // Mock a ModelFilter that accepts only the child node
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.decide(root)).thenReturn(FilterReply.DENY);
        Mockito.when(filter.decide(child)).thenReturn(FilterReply.ACCEPT);

        // Create the processor with the required constructor arguments
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(context, mic);

        // ----- Act -----------------------------------------------------------
        int acceptedCount = processor.secondPhaseTraverse(root, filter);

        // ----- Assert --------------------------------------------------------
        // Only the child should be counted as accepted.
        assertEquals("Only the child model should be accepted by the filter", 1, acceptedCount);
    }
}
