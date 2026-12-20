package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange: create mocks for the dependencies required by ImplicitModelHandler
        Context context = mock(Context.class);
        BeanDescriptionCache beanDescriptionCache = mock(BeanDescriptionCache.class);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        ImplicitModel model = new ImplicitModel();

        // Create the handler with the mocked constructor arguments
        ImplicitModelHandler handler = new ImplicitModelHandler(context, beanDescriptionCache);

        // Act: invoke the method under test
        handler.handle(mic, model);

        // Assert: the handler should have registered the implicit model with the MIC
        verify(mic, times(1)).addImplicitModel(model);
        // No other interactions should have been performed on the MIC
        verifyNoMoreInteractions(mic);
    }
}
