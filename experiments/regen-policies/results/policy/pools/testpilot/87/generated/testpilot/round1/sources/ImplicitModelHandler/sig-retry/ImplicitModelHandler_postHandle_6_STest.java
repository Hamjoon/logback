package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelHandler#postHandle(ModelInterpretationContext, Model)}.
 *
 * The test verifies that when the supplied {@link Model} is **not** an {@link ImplicitModel},
 * the handler does not interact with the {@link ModelInterpretationContext}. This is the
 * expected “no‑op” behaviour for non‑implicit models.
 */
public class ImplicitModelHandler_postHandle_6_STest {

    @Test
    public void testPostHandle_nonImplicitModel_noInteraction() {
        // Arrange: create the handler and mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        ImplicitModelHandler handler = new ImplicitModelHandler(mockContext, mockCache);

        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Model nonImplicitModel = Mockito.mock(Model.class); // not an ImplicitModel

        // Act: invoke the method under test
        handler.postHandle(mic, nonImplicitModel);

        // Assert: the ModelInterpretationContext should have received no interactions
        Mockito.verifyNoMoreInteractions(mic);
    }
}
