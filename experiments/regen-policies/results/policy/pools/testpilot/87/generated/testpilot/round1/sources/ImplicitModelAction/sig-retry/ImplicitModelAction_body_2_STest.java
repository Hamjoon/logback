package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelAction_body_2_STest {

    @Test
    public void testBody() throws Exception {
        // Arrange: create a real interpretation context and push an ImplicitModel onto its stack
        SaxEventInterpretationContext ec = Mockito.spy(new SaxEventInterpretationContext(new ContextBase()));
        ImplicitModel model = new ImplicitModel();
        ec.pushObject(model);

        // Stub error handling methods so they do nothing (and can be verified later)
        Mockito.doNothing().when(ec).addError(Mockito.anyString());
        Mockito.doNothing().when(ec).addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // Act: invoke the body method with a sample body string
        ImplicitModelAction action = new ImplicitModelAction();
        String sampleBody = "sample body text";
        action.body(ec, sampleBody);

        // Assert: the model should have received the body text
        Field bodyField = ImplicitModel.class.getDeclaredField("body");
        bodyField.setAccessible(true);
        String actualBody = (String) bodyField.get(model);
        assertEquals("The ImplicitModel should contain the body set by the action",
                sampleBody, actualBody);

        // Verify that no error was reported to the context
        Mockito.verify(ec, Mockito.never()).addError(Mockito.anyString());
        Mockito.verify(ec, Mockito.never()).addError(Mockito.anyString(), Mockito.any(Throwable.class));
    }
}
