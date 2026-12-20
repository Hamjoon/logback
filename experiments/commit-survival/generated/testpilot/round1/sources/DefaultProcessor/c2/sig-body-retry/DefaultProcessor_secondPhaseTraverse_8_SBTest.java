package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class DefaultProcessor_secondPhaseTraverse_8_SBTest {

    /**
     * Test that {@code DefaultProcessor#secondPhaseTraverse(Model, ModelFilter)} correctly
     * traverses a simple model tree, invokes the handler for each unhandled model whose
     * dependencies are considered started, and returns the total number of handled models.
     */
    @Test
    public void testSecondPhaseTraverse() throws Exception {
        // ----- Arrange ---------------------------------------------------------

        // Mock ModelFilter to always return NEUTRAL (i.e., do not deny traversal)
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(Mockito.any(Model.class))).thenReturn(FilterReply.NEUTRAL);

        // Mock ModelInterpretationContext – the processor passes this to handlers
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // Mock a ModelHandlerBase – we only need to verify that handle/postHandle are called
        ModelHandlerBase handler = mock(ModelHandlerBase.class);
        // make handle/postHandle no‑op (they are void methods)
        doNothing().when(handler).handle(Mockito.any(ModelInterpretationContext.class), Mockito.any(Model.class));
        doNothing().when(handler).postHandle(Mockito.any(ModelInterpretationContext.class), Mockito.any(Model.class));

        // Create a concrete processor that overrides the protected hooks so we can
        // inject our mocks and control the dependency logic.
        TestProcessor processor = new TestProcessor(mic, handler);

        // Build a tiny model tree: root -> child
        NamedComponentModel root = new NamedComponentModel();
        root.setTag("root");
        NamedComponentModel child = new NamedComponentModel();
        child.setTag("child");
        root.addSubModel(child);

        // By default, NamedComponentModel is "unhandled" (i.e., not yet marked as handled)

        // ----- Act -------------------------------------------------------------
        int handledCount = processor.invokeSecondPhaseTraverse(root, filter);

        // ----- Assert ----------------------------------------------------------
        // Both root and child should have been handled → count = 2
        assertEquals("Both models should be handled", 2, handledCount);

        // Verify that the handler was invoked exactly twice, once per model
        verify(handler, times(2)).handle(eq(mic), any(Model.class));
        verify(handler, times(2)).postHandle(eq(mic), any(Model.class));

        // Verify that after traversal each model is marked as handled
        assertTrue("Root model should be marked as handled", root.isHandled());
        assertTrue("Child model should be marked as handled", child.isHandled());
    }

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * A thin subclass of {@link DefaultProcessor} that exposes the protected
     * {@code secondPhaseTraverse} method and overrides the dependency‑related
     * methods so the test can control their behaviour.
     */
    private static class TestProcessor extends DefaultProcessor {
        private final ModelInterpretationContext mic;
        private final ModelHandlerBase handler;

        TestProcessor(ModelInterpretationContext mic, ModelHandlerBase handler) {
            this.mic = mic;
            this.handler = handler;
        }

        // expose the protected method for testing
        int invokeSecondPhaseTraverse(Model model, ModelFilter filter) {
            return secondPhaseTraverse(model, filter);
        }

        // Force all dependencies to be considered started
        @Override
        protected boolean allDependenciesStarted(Model model) {
            return true;
        }

        // No model is considered a direct‑submodel dependency
        @Override
        protected boolean dependencyIsADirectSubmodel(Model model) {
            return false;
        }

        // Return our mock handler for every model
        @Override
        protected ModelHandlerBase createHandler(Model model) {
            return handler;
        }

        // Provide the mocked ModelInterpretationContext to the base class
        @Override
        protected ModelInterpretationContext getModelInterpretationContext() {
            return mic;
        }
    }
}
