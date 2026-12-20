package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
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
import java.util.ArrayList;

/**
 * Tests for {@link DefaultProcessor#secondPhaseTraverse(Model, ModelFilter)}.
 */
public class DefaultProcessor_secondPhaseTraverse_8_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code secondPhaseTraverse}
     * method and supplies deterministic behaviour for the abstract/protected
     * collaborators used by the algorithm.
     */
    private static class TestProcessor extends DefaultProcessor {
        private final ModelHandlerBase handler;

        TestProcessor(Context context,
                      ModelInterpretationContext mic,
                      ModelHandlerBase handler) {
            super(context, mic);
            this.handler = handler;
        }

        /** expose the protected method */
        int invokeSecondPhaseTraverse(Model model, ModelFilter filter) {
            return super.secondPhaseTraverse(model, filter);
        }

        @Override
        protected ModelHandlerBase createHandler(Model model) {
            // always return the mock handler supplied at construction time
            return handler;
        }

        @Override
        protected boolean allDependenciesStarted(Model model) {
            // for the purpose of this test we assume all dependencies are started
            return true;
        }

        @Override
        protected boolean dependencyIsADirectSubmodel(Model model) {
            // not relevant for the happy‑path we are testing
            return false;
        }
    }

    @Test
    public void testSecondPhaseTraverse() {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock the ModelFilter to always return NEUTRAL (i.e. do not deny)
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.decide(Mockito.any(Model.class))).thenReturn(FilterReply.NEUTRAL);

        // Mock a handler that simply records invocations
        ModelHandlerBase handler = Mockito.mock(ModelHandlerBase.class);

        // Build a sub‑model (leaf)
        Model leaf = Mockito.mock(Model.class);
        Mockito.when(leaf.isUnhandled()).thenReturn(true);
        Mockito.when(leaf.isSkipped()).thenReturn(false);
        Mockito.when(leaf.getSubModels()).thenReturn(Collections.emptyList());
        Mockito.when(leaf.getTag()).thenReturn("leaf");
        // markAsHandled is a void method – we just verify later that it was called
        Mockito.doNothing().when(leaf).markAsHandled();

        // Build the root model that contains the leaf
        Model root = Mockito.mock(Model.class);
        Mockito.when(root.isUnhandled()).thenReturn(true);
        Mockito.when(root.isSkipped()).thenReturn(false);
        Mockito.when(root.getTag()).thenReturn("root");
        List<Model> subModels = new ArrayList<>();
        subModels.add(leaf);
        Mockito.when(root.getSubModels()).thenReturn(subModels);
        Mockito.doNothing().when(root).markAsHandled();

        // Mock the required constructor arguments for DefaultProcessor
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        TestProcessor processor = new TestProcessor(context, mic, handler);
        int handledCount = processor.invokeSecondPhaseTraverse(root, filter);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Both root and leaf should have been handled → count = 2
        assertEquals("Both root and leaf should be handled", 2, handledCount);

        // Verify that the handler was invoked for each model
        Mockito.verify(handler, Mockito.times(1)).handle(Mockito.any(), Mockito.eq(root));
        Mockito.verify(handler, Mockito.times(1)).handle(Mockito.any(), Mockito.eq(leaf));

        // Verify that postHandle was also invoked for each model
        Mockito.verify(handler, Mockito.times(1)).postHandle(Mockito.any(), Mockito.eq(root));
        Mockito.verify(handler, Mockito.times(1)).postHandle(Mockito.any(), Mockito.eq(leaf));

        // Verify that each model was marked as handled
        Mockito.verify(root, Mockito.times(1)).markAsHandled();
        Mockito.verify(leaf, Mockito.times(1)).markAsHandled();
    }
}
