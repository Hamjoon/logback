package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange: mock the interpretation context and the SAX attributes
        InterpretationContext ctx = mock(InterpretationContext.class);
        Attributes attrs = mock(Attributes.class);

        // Simulate an empty stack (no object has been pushed yet)
        when(ctx.peekObject()).thenReturn(null);

        // Act: invoke the method under test
        ImplicitModelAction action = new ImplicitModelAction();
        action.begin(ctx, "implicitModel", attrs);

        // Assert: a new ImplicitModel instance must be pushed onto the context stack
        verify(ctx).peekObject();                                 // the action checks the stack
        verify(ctx).pushObject(isA(ImplicitModel.class));         // it pushes an ImplicitModel
        verifyNoMoreInteractions(ctx);                           // no other calls are made
    }
}
