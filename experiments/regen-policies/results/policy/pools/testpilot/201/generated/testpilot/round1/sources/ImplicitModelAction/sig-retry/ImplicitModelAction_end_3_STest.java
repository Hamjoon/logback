package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.event.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

public class ImplicitModelAction_end_3_STest {

    @Test
    public void testEnd() throws ActionException {
        // Arrange: mock the interpretation context to return an ImplicitModel on peekObject()
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);
        ImplicitModel implicitModel = new ImplicitModel();
        Mockito.when(context.peekObject()).thenReturn(implicitModel);

        // Act: invoke the end method
        ImplicitModelAction action = new ImplicitModelAction();
        action.end(context, "someName");

        // Assert: verify that the model was popped and no error was recorded
        Mockito.verify(context).popObject();
        Mockito.verify(context, Mockito.never()).addError(Mockito.anyString(), Mockito.any());
    }
}
