package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

public class IfModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a handler and inject a mock IfModel into the private field
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        IfModelHandler handler = new IfModelHandler(mockContext);
        IfModel mockIfModel = mock(IfModel.class);
        // The handler stores the model in a private field named "ifModel"
        Field f = IfModelHandler.class.getDeclaredField("ifModel");
        f.setAccessible(true);
        f.set(handler, mockIfModel);

        // -----------------------------------------------------------------
        // Scenario 1: model stack is empty -> addError is called
        // -----------------------------------------------------------------
        ModelInterpretationContext micEmpty = mock(ModelInterpretationContext.class);
        when(micEmpty.isModelStackEmpty()).thenReturn(true);

        handler.postHandle(micEmpty, mockIfModel);

        verify(micEmpty).addError("Unexpected unexpected empty model stack.");
        verifyNoMoreInteractions(micEmpty);

        // -----------------------------------------------------------------
        // Scenario 2: top of stack is a different object -> addWarn is called
        // -----------------------------------------------------------------
        ModelInterpretationContext micWrongTop = mock(ModelInterpretationContext.class);
        Model otherModel = mock(Model.class); // a different model object
        when(micWrongTop.isModelStackEmpty()).thenReturn(false);
        when(micWrongTop.peekModel()).thenReturn(otherModel);

        handler.postHandle(micWrongTop, mockIfModel);

        verify(micWrongTop).isModelStackEmpty();
        verify(micWrongTop).peekModel();
        String expectedWarn = "The object [" + otherModel + "] on the top the of the stack is not the expected [" + mockIfModel + "]";
        verify(micWrongTop).addWarn(expectedWarn);
        verifyNoMoreInteractions(micWrongTop);

        // -----------------------------------------------------------------
        // Scenario 3: top of stack is the expected IfModel -> popModel is called
        // -----------------------------------------------------------------
        ModelInterpretationContext micCorrectTop = mock(ModelInterpretationContext.class);
        when(micCorrectTop.isModelStackEmpty()).thenReturn(false);
        when(micCorrectTop.peekModel()).thenReturn(mockIfModel);

        handler.postHandle(micCorrectTop, mockIfModel);

        verify(micCorrectTop).isModelStackEmpty();
        verify(micCorrectTop).peekModel();
        verify(micCorrectTop).popModel();
        verifyNoMoreInteractions(micCorrectTop);
    }
}
