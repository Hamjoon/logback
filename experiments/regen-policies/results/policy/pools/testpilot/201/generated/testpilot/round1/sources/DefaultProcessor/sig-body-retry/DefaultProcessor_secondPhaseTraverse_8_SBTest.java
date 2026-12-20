package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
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
public class DefaultProcessor_secondPhaseTraverse_8_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code secondPhaseTraverse}
     * method and overrides the protected helper methods so that we can control
     * the traversal behaviour.
     */
    private static class TestProcessor extends DefaultProcessor {

        private final ModelHandlerBase handler;

        TestProcessor(Context context,
                      ModelInterpretationContext mic,
                      ModelHandlerBase handler) {
            super(context, mic);
            this.handler = handler;
        }

        /** Expose the protected method for the test. */
        public int invokeSecondPhaseTraverse(Model model, ModelFilter filter) {
            return secondPhaseTraverse(model, filter);
        }

        @Override
        protected ModelHandlerBase createHandler(Model model) {
            // always return the same mock handler
            return handler;
        }

        @Override
        protected boolean allDependenciesStarted(Model model) {
            // for the purpose of this test we assume all dependencies are started
            return true;
        }

        @Override
        protected boolean dependencyIsADirectSubmodel(Model model) {
            // not needed for this scenario
            return false;
        }

        @Override
        public void addError(String msg, Throwable e) {
            // suppress error handling in the test
        }
    }

    @Test
    public void testSecondPhaseTraverse() {
        // ----- arrange -------------------------------------------------------
        // mock handler that will be returned by createHandler
        ModelHandlerBase mockHandler = Mockito.mock(ModelHandlerBase.class);

        // root model
        Model root = Mockito.mock(Model.class);
        // sub‑model
        Model sub = Mockito.mock(Model.class);

        // sub‑model list for the root
        List<Model> rootSubs = Collections.singletonList(sub);
        // root has one sub‑model, sub has none
        Mockito.when(root.getSubModels()).thenReturn(rootSubs);
        Mockito.when(sub.getSubModels()).thenReturn(Collections.emptyList());

        // both models are unhandled and not skipped
        Mockito.when(root.isUnhandled()).thenReturn(true);
        Mockito.when(sub.isUnhandled()).thenReturn(true);
        Mockito.when(root.isSkipped()).thenReturn(false);
        Mockito.when(sub.isSkipped()).thenReturn(false);

        // tags (used only for error messages)
        Mockito.when(root.getTag()).thenReturn("root");
        Mockito.when(sub.getTag()).thenReturn("sub");

        // filter that always returns NEUTRAL
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.decide(root)).thenReturn(FilterReply.NEUTRAL);
        Mockito.when(filter.decide(sub)).thenReturn(FilterReply.NEUTRAL);

        // mock Context and ModelInterpretationContext required by DefaultProcessor
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // instantiate the processor with the mocked handler
        TestProcessor processor = new TestProcessor(context, mic, mockHandler);

        // ----- act -----------------------------------------------------------
        int count = processor.invokeSecondPhaseTraverse(root, filter);

        // ----- assert --------------------------------------------------------
        // we expect both root and sub to be handled → count == 2
        assertEquals("Both models should be handled", 2, count);

        // verify that handle and postHandle were called for each model
        Mockito.verify(mockHandler).handle(Mockito.isNull(), Mockito.eq(root));
        Mockito.verify(mockHandler).handle(Mockito.isNull(), Mockito.eq(sub));
        Mockito.verify(mockHandler).postHandle(Mockito.isNull(), Mockito.eq(root));
        Mockito.verify(mockHandler).postHandle(Mockito.isNull(), Mockito.eq(sub));
    }
}
