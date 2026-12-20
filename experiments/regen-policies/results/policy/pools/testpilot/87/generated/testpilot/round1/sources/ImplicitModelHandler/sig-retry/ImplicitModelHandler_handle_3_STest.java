package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests for {@link ImplicitModelHandler#handle(InterpretationContext, Model)}.
 *
 * The test verifies that when the supplied {@link Model} is **not** an {@link ImplicitModel},
 * the handler returns immediately and does not interact with the {@link InterpretationContext}.
 */
public class ImplicitModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange: mocks for the required constructor arguments
        Context context = Mockito.mock(Context.class);
        BeanDescriptionCache beanDescriptionCache = Mockito.mock(BeanDescriptionCache.class);

        // Mock the InterpretationContext that will be passed to the handler
        InterpretationContext mic = Mockito.mock(InterpretationContext.class);

        // Mock a Model that is NOT an ImplicitModel
        Model nonImplicitModel = Mockito.mock(Model.class);

        // Act: create the handler and invoke the method under test
        ImplicitModelHandler handler = new ImplicitModelHandler(context, beanDescriptionCache);
        handler.handle(mic, nonImplicitModel);

        // Assert: the handler must not have called any method on the context
        verifyNoInteractions(mic);
    }
}
