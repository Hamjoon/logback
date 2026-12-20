package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link DefaultProcessor#mainTraverse(Model, ModelFilter)}.
 *
 * The test verifies that when the {@link ModelFilter} rejects the root model,
 * the traversal stops immediately and the method returns {@code 0},
 * even if the root model has children that would otherwise be accepted.
 */
public class DefaultProcessor_mainTraverse_7_STest {

    /**
     * A thin wrapper that makes the protected {@code mainTraverse} method
     * accessible to the test code.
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
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock a child model – it will never be visited because the root is
        // filtered out.
        Model child = Mockito.mock(Model.class);
        Mockito.when(child.getChildren()).thenReturn(Collections.emptyList());

        // Mock the root model – it has one child.
        Model root = Mockito.mock(Model.class);
        List<Model> rootChildren = Collections.singletonList(child);
        Mockito.when(root.getChildren()).thenReturn(rootChildren);

        // Mock a ModelFilter:
        // - reject the root model (return false)
        // - accept any other model (return true) – this should never be called.
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.accept(root)).thenReturn(false);
        Mockito.when(filter.accept(child)).thenReturn(true);

        // Create the processor and give it dummy context and interpretation
        // context (required by {@link DefaultProcessor}).
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        TestProcessor processor = new TestProcessor(context, mic);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        int result = processor.invokeMainTraverse(root, filter);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Because the root model is rejected, the traversal should not
        // descend into its children and the returned count must be zero.
        assertEquals("When the root model is filtered out, mainTraverse should return 0",
                0, result);

        // Verify that the filter was consulted exactly once – for the root.
        Mockito.verify(filter, Mockito.times(1)).accept(root);
        // The child should never be examined.
        Mockito.verify(filter, Mockito.never()).accept(child);
    }
}
