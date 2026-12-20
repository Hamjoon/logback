package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NOPSiftModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange: create mocks for the context, the interpretation context and the model
        Context context = mock(Context.class);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);

        // Act: invoke the NOP handler
        NOPSiftModelHandler handler = new NOPSiftModelHandler(context);
        handler.handle(mic, model);

        // Assert: no interactions should have occurred with either mock
        verifyNoInteractions(context);
        verifyNoInteractions(mic);
        verifyNoInteractions(model);
    }
}
