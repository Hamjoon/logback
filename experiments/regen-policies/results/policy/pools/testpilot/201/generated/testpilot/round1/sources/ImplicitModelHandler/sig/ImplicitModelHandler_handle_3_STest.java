package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange: create a mock ModelInterpretationContext and a concrete ImplicitModel instance
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        ImplicitModel model = new ImplicitModel();

        // Act: invoke the method under test
        new ImplicitModelHandler().handle(mic, model);

        // Assert: the handler should have registered the implicit model with the MIC
        verify(mic, times(1)).addImplicitModel(model);
        // No other interactions should have been performed on the MIC
        verifyNoMoreInteractions(mic);
    }
}
