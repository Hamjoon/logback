package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IfModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws ModelHandlerException {
        // --------------------------------------------------------------------
        // Scenario 1: empty model stack -> addError is called and method returns
        // --------------------------------------------------------------------
        ModelInterpretationContext micEmpty = mock(ModelInterpretationContext.class);
        when(micEmpty.isModelStackEmpty()).thenReturn(true);

        // IfModelHandler requires a Context in its constructor
        Context mockContext = mock(Context.class);
        IfModelHandler handler = spy(new IfModelHandler(mockContext));
        IfModel ifModel = new IfModel();

        handler.postHandle(micEmpty, ifModel);

        // verify that an error was added (protected method, visible in same package)
        verify(handler).addError(contains("Unexpected unexpected empty model stack."));
        // no further interactions with the context
        verifyNoMoreInteractions(micEmpty);

        // --------------------------------------------------------------------
        // Scenario 2: non‑empty stack but top element is NOT the IfModel -> addWarn
        // --------------------------------------------------------------------
        ModelInterpretationContext micWrongTop = mock(ModelInterpretationContext.class);
        when(micWrongTop.isModelStackEmpty()).thenReturn(false);
        Model otherModel = mock(Model.class); // a different model object
        when(micWrongTop.peekModel()).thenReturn(otherModel);

        // reset interactions on the handler spy
        reset(handler);
        handler.postHandle(micWrongTop, ifModel);

        // a warning should be issued
        verify(handler).addWarn(contains(
                "The object [" + otherModel + "] on the top the of the stack is not the expected [" + ifModel));
        // popModel must NOT be called
        verify(micWrongTop, never()).popModel();

        // --------------------------------------------------------------------
        // Scenario 3: non‑empty stack and top element IS the IfModel -> popModel
        // --------------------------------------------------------------------
        ModelInterpretationContext micCorrectTop = mock(ModelInterpretationContext.class);
        when(micCorrectTop.isModelStackEmpty()).thenReturn(false);
        when(micCorrectTop.peekModel()).thenReturn(ifModel);

        reset(handler);
        handler.postHandle(micCorrectTop, ifModel);

        // popModel should be invoked exactly once
        verify(micCorrectTop).popModel();
        // no error or warning should be added
        verify(handler, never()).addError(anyString());
        verify(handler, never()).addWarn(anyString());

        // Ensure the calls happened in the expected order for scenario 3
        InOrder inOrder = inOrder(micCorrectTop);
        inOrder.verify(micCorrectTop).isModelStackEmpty();
        inOrder.verify(micCorrectTop).peekModel();
        inOrder.verify(micCorrectTop).popModel();
    }
}
