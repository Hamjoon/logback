package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ModelFilter;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultProcessor_mainTraverse_7_SBTest {

    /**
     * A thin wrapper around {@link DefaultProcessor} that makes the protected
     * {@code mainTraverse} method publicly accessible and allows us to inject a
     * mock {@link ModelHandlerBase} via {@code createHandler}.
     */
    private static class TestProcessor extends DefaultProcessor {
        /** handler that will be returned by {@link #createHandler(Model)} */
        ModelHandlerBase handlerToReturn;

        TestProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        @Override
        protected ModelHandlerBase createHandler(Model model) {
            return handlerToReturn;
        }

        public int callMainTraverse(Model model, ModelFilter filter) {
            return super.mainTraverse(model, filter);
        }
    }

    @Test
    public void testMainTraverse() {
        // --------------------------------------------------------------------
        // 1. Verify that a DENY reply from the filter short‑circuits the traversal
        // --------------------------------------------------------------------
        ModelFilter denyFilter = Mockito.mock(ModelFilter.class);
        Mockito.when(denyFilter.decide(Mockito.any(Model.class))).thenReturn(FilterReply.DENY);

        Model anyModel = Mockito.mock(Model.class);
        // create a processor with dummy context & mic (they are not used in this test)
        Context dummyContext = Mockito.mock(Context.class);
        ModelInterpretationContext dummyMic = Mockito.mock(ModelInterpretationContext.class);
        TestProcessor processor = new TestProcessor(dummyContext, dummyMic);

        int deniedResult = processor.callMainTraverse(anyModel, denyFilter);
        assertThat("When the filter returns DENY the method must return DENIED",
                deniedResult, is(DefaultProcessor.DENIED));

        // --------------------------------------------------------------------
        // 2. Normal traversal:
        //    - root model is unhandled and not skipped → handler.handle is invoked
        //    - root has one child that is already handled → no handler for child
        //    - postHandle must be called exactly once for the root
        //    - the returned count must equal the number of handled models (1)
        // --------------------------------------------------------------------
        // Mock filter that always returns NEUTRAL
        ModelFilter neutralFilter = Mockito.mock(ModelFilter.class);
        Mockito.when(neutralFilter.decide(Mockito.any(Model.class))).thenReturn(FilterReply.NEUTRAL);

        // Child model (already handled)
        Model child = Mockito.mock(Model.class);
        Mockito.when(child.isUnhandled()).thenReturn(false);
        Mockito.when(child.isSkipped()).thenReturn(false);
        Mockito.when(child.getSubModels()).thenReturn(Collections.emptyList());
        Mockito.when(child.getTag()).thenReturn("child");

        // Root model (unhandled, not skipped, has the child)
        Model root = Mockito.mock(Model.class);
        Mockito.when(root.isUnhandled()).thenReturn(true);
        Mockito.when(root.isSkipped()).thenReturn(false);
        Mockito.when(root.getSubModels()).thenReturn(Arrays.asList(child));
        Mockito.when(root.getTag()).thenReturn("root");

        // Mock handler that will be returned by createHandler
        ModelHandlerBase mockHandler = Mockito.mock(ModelHandlerBase.class);
        processor.handlerToReturn = mockHandler;

        // Execute traversal
        int handledCount = processor.callMainTraverse(root, neutralFilter);

        // Verify the count
        assertThat("Only the root model should be handled", handledCount, is(1));

        // Verify that the handler was asked to handle the root model
        Mockito.verify(mockHandler, Mockito.times(1))
                .handle(Mockito.any(), Mockito.eq(root));

        // Verify that postHandle was called once for the root
        Mockito.verify(mockHandler, Mockito.times(1))
                .postHandle(Mockito.any(), Mockito.eq(root));

        // Verify that the root was marked as handled
        Mockito.verify(root, Mockito.times(1)).markAsHandled();

        // Verify that the child was never passed to the handler
        Mockito.verify(mockHandler, Mockito.never()).handle(Mockito.any(), Mockito.eq(child));
        Mockito.verify(mockHandler, Mockito.never()).postHandle(Mockito.any(), Mockito.eq(child));
    }
}
