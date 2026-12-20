package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.ArgumentMatchers;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class DefaultProcessor_mainTraverse_7_SBTest {

    /**
     * A thin subclass that exposes the protected {@code mainTraverse} method and
     * supplies a deterministic {@code createHandler} implementation.
     */
    private static class TestProcessor extends DefaultProcessor {
        private final ModelHandlerBase handler;

        TestProcessor(Context context,
                      ModelInterpretationContext mic,
                      ModelHandlerBase handler) {
            super(context, mic);
            this.handler = handler;
        }

        @Override
        protected ModelHandlerBase createHandler(Model model) {
            // Return the same mock handler for every unhandled model.
            return handler;
        }

        public int invokeMainTraverse(Model model, ModelFilter filter) {
            return super.mainTraverse(model, filter);
        }
    }

    @Test
    public void testMainTraverse() {
        // --------------------------------------------------------------------
        // Mocks for the models
        // --------------------------------------------------------------------
        Model root = mock(Model.class);
        Model sub1 = mock(Model.class);
        Model sub2 = mock(Model.class);

        // root configuration
        when(root.isUnhandled()).thenReturn(true);
        when(root.isSkipped()).thenReturn(false);
        when(root.getSubModels()).thenReturn(Arrays.asList(sub1, sub2));
        when(root.getTag()).thenReturn("root");

        // sub1 configuration (already handled, should be ignored by handler)
        when(sub1.isUnhandled()).thenReturn(false);
        when(sub1.isSkipped()).thenReturn(false);
        when(sub1.getSubModels()).thenReturn(Collections.emptyList());
        when(sub1.getTag()).thenReturn("sub1");

        // sub2 configuration (unhandled, should be processed)
        when(sub2.isUnhandled()).thenReturn(true);
        when(sub2.isSkipped()).thenReturn(false);
        when(sub2.getSubModels()).thenReturn(Collections.emptyList());
        when(sub2.getTag()).thenReturn("sub2");

        // --------------------------------------------------------------------
        // Mock for the filter – never denies
        // --------------------------------------------------------------------
        ModelFilter filter = mock(ModelFilter.class);
        when(filter.decide(ArgumentMatchers.any(Model.class))).thenReturn(FilterReply.NEUTRAL);

        // --------------------------------------------------------------------
        // Mock for the handler – we only verify interactions
        // --------------------------------------------------------------------
        ModelHandlerBase handler = mock(ModelHandlerBase.class);

        // --------------------------------------------------------------------
        // Context and ModelInterpretationContext required by DefaultProcessor
        // --------------------------------------------------------------------
        Context ctx = mock(Context.class);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // --------------------------------------------------------------------
        // Processor under test
        // --------------------------------------------------------------------
        TestProcessor processor = new TestProcessor(ctx, mic, handler);
        processor.setContext(ctx); // ContextAwareBase needs a context

        // --------------------------------------------------------------------
        // Execute
        // --------------------------------------------------------------------
        int handledCount = processor.invokeMainTraverse(root, filter);

        // --------------------------------------------------------------------
        // Assertions
        // --------------------------------------------------------------------
        // Two models (root and sub2) are unhandled and should be handled.
        assertEquals("Handled count should be 2 (root + sub2)", 2, handledCount);

        // Verify that the filter was consulted for each model (root, sub1, sub2)
        verify(filter, times(3)).decide(ArgumentMatchers.any(Model.class));

        // Verify that handler.handle and postHandle are called for root and sub2
        InOrder inOrder = inOrder(handler);
        // first call for root
        inOrder.verify(handler).handle(eq(mic), eq(root));
        // second call for sub2
        inOrder.verify(handler).handle(eq(mic), eq(sub2));

        // postHandle calls (order not important relative to each other)
        verify(handler, times(2)).postHandle(eq(mic), ArgumentMatchers.any(Model.class));

        // Verify that markAsHandled was called for the handled models
        verify(root).markAsHandled();
        verify(sub2).markAsHandled();
        // sub1 should never be marked as handled because it was already handled
        verify(sub1, never()).markAsHandled();

        // Ensure no unexpected interactions
        verifyNoMoreInteractions(root, sub1, sub2, filter, handler);
    }
}
