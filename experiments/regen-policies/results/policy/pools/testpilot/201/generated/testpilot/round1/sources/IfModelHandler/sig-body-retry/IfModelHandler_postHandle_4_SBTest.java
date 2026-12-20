package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IfModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // common objects
        // -----------------------------------------------------------------
        // mock the model that the handler expects
        IfModel ifModel = mock(IfModel.class);

        // mock a Context required by the IfModelHandler constructor
        Context mockContext = mock(Context.class);

        // create a real handler and inject the mock IfModel via reflection
        IfModelHandler realHandler = new IfModelHandler(mockContext);
        Field f = IfModelHandler.class.getDeclaredField("ifModel");
        f.setAccessible(true);
        f.set(realHandler, ifModel);

        // spy the handler so we can verify protected addError/addWarn calls
        IfModelHandler handler = Mockito.spy(realHandler);

        // -----------------------------------------------------------------
        // 1) mic.isModelStackEmpty() == true  -> addError is called
        // -----------------------------------------------------------------
        ModelInterpretationContext micEmpty = mock(ModelInterpretationContext.class);
        when(micEmpty.isModelStackEmpty()).thenReturn(true);

        handler.postHandle(micEmpty, ifModel);

        verify(handler, times(1)).addError(contains("Unexpected unexpected empty model stack."));
        // no further interaction with the context
        verifyNoMoreInteractions(micEmpty);
        clearInvocations(handler);

        // -----------------------------------------------------------------
        // 2) stack not empty, peekModel returns a different object -> addWarn
        // -----------------------------------------------------------------
        ModelInterpretationContext micWrongTop = mock(ModelInterpretationContext.class);
        Model otherModel = mock(Model.class); // a different model, not the expected IfModel
        when(micWrongTop.isModelStackEmpty()).thenReturn(false);
        when(micWrongTop.peekModel()).thenReturn(otherModel);

        handler.postHandle(micWrongTop, ifModel);

        verify(handler, times(1)).addWarn(contains(
                "The object [" + otherModel + "] on the top the of the stack is not the expected [" + ifModel));
        verify(micWrongTop, never()).popModel();
        clearInvocations(handler);

        // -----------------------------------------------------------------
        // 3) stack not empty, peekModel returns the expected IfModel -> popModel
        // -----------------------------------------------------------------
        ModelInterpretationContext micCorrectTop = mock(ModelInterpretationContext.class);
        when(micCorrectTop.isModelStackEmpty()).thenReturn(false);
        when(micCorrectTop.peekModel()).thenReturn(ifModel);

        handler.postHandle(micCorrectTop, ifModel);

        verify(micCorrectTop, times(1)).popModel();
        verify(handler, never()).addError(anyString());
        verify(handler, never()).addWarn(anyString());
    }
}
