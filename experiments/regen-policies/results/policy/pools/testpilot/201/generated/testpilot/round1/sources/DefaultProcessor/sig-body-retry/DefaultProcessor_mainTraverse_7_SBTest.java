package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelFilter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;

/**
 * Test for {@link DefaultProcessor#mainTraverse(Model, ModelFilter)}.
 */
public class DefaultProcessor_mainTraverse_7_SBTest {

    /**
     * A thin subclass that exposes the protected {@code mainTraverse} method
     * and supplies a mock {@link ModelHandlerBase} via {@code createHandler}.
     */
    private static class TestProcessor extends DefaultProcessor {

        // the mock handler that will be returned by createHandler
        ModelHandlerBase handlerMock;

        /**
         * DefaultProcessor requires a {@link Context} and a {@link ModelInterpretationContext}
         * in its constructor.  For the purpose of this test we provide simple mocks.
         */
        TestProcessor() {
            super(Mockito.mock(Context.class), Mockito.mock(ModelInterpretationContext.class));
        }

        @Override
        protected ModelHandlerBase createHandler(Model model) {
            // lazily create a mock handler – the same instance is used for every call
            if (handlerMock == null) {
                handlerMock = Mockito.mock(ModelHandlerBase.class);
            }
            return handlerMock;
        }

        /** expose the protected method for the test */
        public int invokeMainTraverse(Model model, ModelFilter filter) {
            return super.mainTraverse(model, filter);
        }

        /** suppress error logging during the test */
        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op – keep the test output clean
        }
    }

    @Test
    public void testMainTraverse() {
        // ------------------------------------------------------------
        // Arrange – build a tiny model tree:
        //   root (unhandled) → child (already handled)
        // ------------------------------------------------------------
        Model root = Mockito.mock(Model.class);
        Model child = Mockito.mock(Model.class);

        // root characteristics
        Mockito.when(root.isUnhandled()).thenReturn(true);
        Mockito.when(root.isSkipped()).thenReturn(false);
        Mockito.when(root.getSubModels()).thenReturn(Collections.singletonList(child));
        Mockito.when(root.getTag()).thenReturn("root");

        // child characteristics – it is *not* unhandled, so no handler should be invoked
        Mockito.when(child.isUnhandled()).thenReturn(false);
        Mockito.when(child.isSkipped()).thenReturn(false);
        Mockito.when(child.getSubModels()).thenReturn(Collections.emptyList());
        Mockito.when(child.getTag()).thenReturn("child");

        // ------------------------------------------------------------
        // Arrange – a permissive filter (never denies)
        // ------------------------------------------------------------
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.decide(Mockito.any(Model.class))).thenReturn(FilterReply.NEUTRAL);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        TestProcessor processor = new TestProcessor();
        int handledCount = processor.invokeMainTraverse(root, filter);

        // ------------------------------------------------------------
        // Assert – only the root should have been handled (count == 1)
        // ------------------------------------------------------------
        assertEquals("Only the root model should be counted as handled", 1, handledCount);

        // Verify that the mock handler was called exactly once for the root model
        Mockito.verify(processor.handlerMock, Mockito.times(1))
                .handle(Mockito.any(), Mockito.eq(root));
        Mockito.verify(processor.handlerMock, Mockito.times(1))
                .postHandle(Mockito.any(), Mockito.eq(root));

        // Verify that the handler was *not* invoked for the child model
        Mockito.verify(processor.handlerMock, Mockito.never())
                .handle(Mockito.any(), Mockito.eq(child));
        Mockito.verify(processor.handlerMock, Mockito.never())
                .postHandle(Mockito.any(), Mockito.eq(child));
    }
}
