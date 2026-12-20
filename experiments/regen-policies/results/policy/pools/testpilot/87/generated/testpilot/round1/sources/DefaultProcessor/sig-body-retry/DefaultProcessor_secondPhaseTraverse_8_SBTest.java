package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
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

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

/**
 * Tests the protected {@code secondPhaseTraverse} method of {@link DefaultProcessor}.
 * The test uses a concrete subclass that exposes the method and overrides the
 * dependency‑related checks so that the traversal logic can be exercised without
 * needing the full Logback infrastructure.
 */
public class DefaultProcessor_secondPhaseTraverse_8_SBTest {

    /**
     * Verifies that {@code secondPhaseTraverse} correctly:
     * <ul>
     *   <li>asks the {@link ModelFilter} for a decision (NEUTRAL in this test),</li>
     *   <li>creates a handler for an unhandled model whose dependencies are considered started,</li>
     *   <li>invokes {@code handle} and {@code postHandle} on the handler,</li>
     *   <li>marks the model as handled, and</li>
     *   <li>recursively processes sub‑models, accumulating the total count.</li>
     * </ul>
     */
    @Test
    public void testSecondPhaseTraverse() throws Exception {
        // -----------------------------------------------------------------
        // Mocks for the model hierarchy
        // -----------------------------------------------------------------
        Model root = Mockito.mock(Model.class);
        Model child = Mockito.mock(Model.class);

        // root configuration
        Mockito.when(root.isUnhandled()).thenReturn(true);
        Mockito.when(root.isSkipped()).thenReturn(false);
        Mockito.when(root.getTag()).thenReturn("root");
        Mockito.when(root.getSubModels()).thenReturn(Collections.singletonList(child));

        // child configuration
        Mockito.when(child.isUnhandled()).thenReturn(true);
        Mockito.when(child.isSkipped()).thenReturn(false);
        Mockito.when(child.getTag()).thenReturn("child");
        Mockito.when(child.getSubModels()).thenReturn(Collections.emptyList());

        // -----------------------------------------------------------------
        // Mock for the ModelFilter – always NEUTRAL (i.e. do not deny)
        // -----------------------------------------------------------------
        ModelFilter filter = Mockito.mock(ModelFilter.class);
        Mockito.when(filter.decide(Mockito.any(Model.class))).thenReturn(FilterReply.NEUTRAL);

        // -----------------------------------------------------------------
        // Mock for the handler that will be returned by the processor
        // -----------------------------------------------------------------
        ModelHandlerBase mockHandler = Mockito.mock(ModelHandlerBase.class);
        // No behaviour needed – just verify that the methods are invoked

        // -----------------------------------------------------------------
        // Concrete processor that exposes the protected method and overrides
        // the dependency checks so that they always succeed.
        // -----------------------------------------------------------------
        class TestProcessor extends DefaultProcessor {

            TestProcessor(Context ctx, ModelInterpretationContext mic) {
                super(ctx, mic);
            }

            @Override
            protected ModelHandlerBase createHandler(Model m) {
                return mockHandler;
            }

            @Override
            protected boolean allDependenciesStarted(Model m) {
                return true; // pretend all dependencies are ready
            }

            @Override
            protected boolean dependencyIsADirectSubmodel(Model m) {
                return false; // not a direct sub‑model dependency
            }

            // expose the protected method for the test
            public int invokeSecondPhaseTraverse(Model m, ModelFilter f) {
                return super.secondPhaseTraverse(m, f);
            }
        }

        // -----------------------------------------------------------------
        // Build the processor with mocked constructor arguments
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        TestProcessor processor = new TestProcessor(mockContext, mockMic);

        // The DefaultProcessor expects a non‑null ModelInterpretationContext (mic).
        // We inject a simple mock via reflection in case the field is accessed directly.
        Field micField = DefaultProcessor.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(processor, mockMic);

        // -----------------------------------------------------------------
        // Execute the method under test
        // -----------------------------------------------------------------
        int count = processor.invokeSecondPhaseTraverse(root, filter);

        // -----------------------------------------------------------------
        // Assertions
        // -----------------------------------------------------------------
        assertEquals("Both root and child should be handled", 2, count);

        // Verify that the filter was consulted for each model
        Mockito.verify(filter).decide(root);
        Mockito.verify(filter).decide(child);

        // Verify handler interactions
        Mockito.verify(mockHandler).handle(Mockito.any(), Mockito.eq(root));
        Mockito.verify(mockHandler).handle(Mockito.any(), Mockito.eq(child));
        Mockito.verify(mockHandler).postHandle(Mockito.any(), Mockito.eq(root));
        Mockito.verify(mockHandler).postHandle(Mockito.any(), Mockito.eq(child));

        // Verify that models were marked as handled
        Mockito.verify(root).markAsHandled();
        Mockito.verify(child).markAsHandled();
    }
}
