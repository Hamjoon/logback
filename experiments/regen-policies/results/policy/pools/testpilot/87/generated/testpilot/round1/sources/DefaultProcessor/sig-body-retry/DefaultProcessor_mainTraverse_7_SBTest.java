package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;

/**
 * Tests the protected {@code mainTraverse(Model, ModelFilter)} method of
 * {@link DefaultProcessor}. The test uses a concrete subclass that exposes the
 * method and overrides {@code createHandler} to return a mock handler.
 */
public class DefaultProcessor_mainTraverse_7_SBTest {

    /**
     * A thin concrete subclass that makes {@code mainTraverse} public and
     * supplies a mock {@link ModelHandlerBase} via {@code createHandler}.
     */
    private static class TestProcessor extends DefaultProcessor {
        private final ModelHandlerBase mockHandler;

        TestProcessor(Context context,
                      ModelInterpretationContext mic,
                      ModelHandlerBase mockHandler) {
            super(context, mic);
            this.mockHandler = mockHandler;
        }

        @Override
        protected ModelHandlerBase createHandler(Model model) {
            // always return the mock handler for any model
            return mockHandler;
        }

        /** Expose the protected method for testing. */
        public int invokeMainTraverse(Model model, ModelFilter filter) {
            return super.mainTraverse(model, filter);
        }
    }

    @Test
    public void testMainTraverse() {
        // ----- arrange ---------------------------------------------------------

        // Mock the filter – it will allow every model.
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.decide(Mockito.any(Model.class))).thenReturn(FilterReply.NEUTRAL);

        // Mock a child model (already handled, so it should not trigger a handler).
        Model child = Mockito.mock(Model.class);
        Mockito.when(child.isUnhandled()).thenReturn(false);
        Mockito.when(child.isSkipped()).thenReturn(false);
        Mockito.when(child.getSubModels()).thenReturn(Collections.emptyList());
        Mockito.when(child.getTag()).thenReturn("child");

        // Mock the root model (unhandled, not skipped, has one child).
        Model root = Mockito.mock(Model.class);
        Mockito.when(root.isUnhandled()).thenReturn(true);
        Mockito.when(root.isSkipped()).thenReturn(false);
        Mockito.when(root.getSubModels()).thenReturn(Collections.singletonList(child));
        Mockito.when(root.getTag()).thenReturn("root");

        // Mock the handler that will be returned by createHandler().
        ModelHandlerBase handler = Mockito.mock(ModelHandlerBase.class);

        // Mock the required constructor arguments for DefaultProcessor.
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // Create the processor under test.
        TestProcessor processor = new TestProcessor(context, mic, handler);

        // ----- act -------------------------------------------------------------

        int handledCount = processor.invokeMainTraverse(root, filter);

        // ----- assert ----------------------------------------------------------

        // Only the root model is unhandled, therefore count must be 1.
        assertEquals("Exactly one model should be handled", 1, handledCount);

        // Verify that the handler was invoked for the root model only.
        Mockito.verify(handler, Mockito.times(1))
                .handle(Mockito.any(ModelInterpretationContext.class), Mockito.eq(root));
        Mockito.verify(handler, Mockito.times(1))
                .postHandle(Mockito.any(ModelInterpretationContext.class), Mockito.eq(root));

        // No interaction with the child model should happen.
        Mockito.verify(handler, Mockito.never())
                .handle(Mockito.any(ModelInterpretationContext.class), Mockito.eq(child));
        Mockito.verify(handler, Mockito.never())
                .postHandle(Mockito.any(ModelInterpretationContext.class), Mockito.eq(child));
    }
}
