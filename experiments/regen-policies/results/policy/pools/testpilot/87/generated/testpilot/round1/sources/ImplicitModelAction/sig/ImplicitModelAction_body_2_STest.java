package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Stack;

import static org.junit.Assert.*;

public class ImplicitModelAction_body_2_STest {

    @Test
    public void testBody() throws ActionException {
        // Arrange: create a mock interpretation context with a stack that contains an ImplicitModel
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Stack<Object> stack = new Stack<>();
        ImplicitModel model = new ImplicitModel();
        stack.push(model);
        Mockito.when(ec.getObjectStack()).thenReturn(stack);
        // Stub error handling methods so they do nothing
        Mockito.doNothing().when(ec).addError(Mockito.anyString());
        Mockito.doNothing().when(ec).addError(Mockito.anyString(), Mockito.anyInt());

        // Act: invoke the body method with a sample body string
        ImplicitModelAction action = new ImplicitModelAction();
        String sampleBody = "sample body text";
        action.body(ec, sampleBody);

        // Assert: the model should have received the body text
        assertEquals("The ImplicitModel should contain the body set by the action",
                sampleBody, model.getBody());

        // Verify that no error was reported to the context
        Mockito.verify(ec, Mockito.never()).addError(Mockito.anyString());
        Mockito.verify(ec, Mockito.never()).addError(Mockito.anyString(), Mockito.anyInt());
    }
}
