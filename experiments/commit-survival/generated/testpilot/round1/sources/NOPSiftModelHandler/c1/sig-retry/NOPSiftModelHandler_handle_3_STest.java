package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NOPSiftModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange: create mocks for the context, the interpretation context and the model
        Context context = mock(Context.class);
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);

        // Act: invoke the NOP handler
        NOPSiftModelHandler handler = new NOPSiftModelHandler(context);
        handler.handle(mic, model);

        // Assert: no exception was thrown and the handler performed no interactions
        // (i.e., it truly is a no‑op)
        verifyNoInteractions(mic, model);
    }
}
