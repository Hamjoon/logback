package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link DefaultProcessor#secondPhaseTraverse(Model, ModelFilter)}.
 * The test builds a tiny model tree (root → child1, child2) and a {@link ModelFilter}
 * that accepts the root and {@code child1} but denies {@code child2}. The expected
 * return value of {@code secondPhaseTraverse} is the number of model nodes that
 * the filter accepts (2 in this case). The test also verifies that the filter
 * is consulted for every node in the tree.
 */
public class DefaultProcessor_secondPhaseTraverse_8_STest {

    /**
     * Minimal concrete {@link Model} implementation that only supplies children.
     * All other behaviour of {@link Model} is left to the default implementation
     * (or is irrelevant for this test).
     */
    private static class SimpleModel extends Model {
        private final List<Model> children;

        SimpleModel(List<Model> children) {
            this.children = children;
        }

        @Override
        public List<Model> getModelChildren() {
            return children;
        }
    }

    @Test
    public void testSecondPhaseTraverse() {
        // --------------------------------------------------------------------
        // Arrange: mock the Context required by DefaultProcessor
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // --------------------------------------------------------------------
        // Arrange: mock a ModelInterpretationContext (required by the ctor)
        // --------------------------------------------------------------------
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // --------------------------------------------------------------------
        // Arrange: create a simple model tree (root → child1, child2)
        // --------------------------------------------------------------------
        SimpleModel child1 = new SimpleModel(Collections.emptyList());
        SimpleModel child2 = new SimpleModel(Collections.emptyList());
        SimpleModel root   = new SimpleModel(Arrays.asList(child1, child2));

        // --------------------------------------------------------------------
        // Arrange: mock a ModelFilter that accepts root and child1, denies child2
        // --------------------------------------------------------------------
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.decide(root)).thenReturn(FilterReply.ACCEPT);
        Mockito.when(filter.decide(child1)).thenReturn(FilterReply.ACCEPT);
        Mockito.when(filter.decide(child2)).thenReturn(FilterReply.DENY);

        // --------------------------------------------------------------------
        // Act: invoke the protected method (accessible because the test is in the
        // same package) on a freshly created DefaultProcessor instance.
        // --------------------------------------------------------------------
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);
        int acceptedCount = processor.secondPhaseTraverse(root, filter);

        // --------------------------------------------------------------------
        // Assert: only the accepted nodes should be counted
        // --------------------------------------------------------------------
        assertEquals("The number of accepted model nodes should be 2 (root + child1)",
                2, acceptedCount);

        // Verify that the filter was consulted for every node in the tree
        Mockito.verify(filter).decide(root);
        Mockito.verify(filter).decide(child1);
        Mockito.verify(filter).decide(child2);
    }
}
