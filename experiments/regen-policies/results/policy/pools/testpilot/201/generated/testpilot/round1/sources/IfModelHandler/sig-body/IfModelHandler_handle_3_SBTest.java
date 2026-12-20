package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IfModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange ------------------------------------------------------------
        // mock the Context – we only need it to be present, no specific behaviour
        Context mockContext = mock(Context.class);

        // mock the ModelInterpretationContext – we want to verify that pushModel is called
        ModelInterpretationContext mockMic = mock(ModelInterpretationContext.class);

        // mock an IfModel with an empty condition string
        IfModel mockIfModel = mock(IfModel.class);
        when(mockIfModel.getLineNumber()).thenReturn(42);
        when(mockIfModel.getCondition()).thenReturn(""); // empty condition

        // The handler under test
        IfModelHandler handler = new IfModelHandler();
        // ModelHandlerBase (the superclass) provides a protected 'context' field;
        // it also offers a public setter in the real Logback code.
        handler.setContext(mockContext);

        // Act ----------------------------------------------------------------
        handler.handle(mockMic, mockIfModel);

        // Assert -------------------------------------------------------------
        // Verify that the model was pushed onto the interpretation context
        verify(mockMic, times(1)).pushModel(mockIfModel);

        // No error or info should have been logged to the context for an empty condition
        verifyNoInteractions(mockContext);
    }
}
