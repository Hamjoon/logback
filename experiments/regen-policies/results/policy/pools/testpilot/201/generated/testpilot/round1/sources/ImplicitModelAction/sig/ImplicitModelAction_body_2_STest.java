package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class ImplicitModelAction_body_2_STest {

    @Test
    public void testBody() {
        // Arrange: create the action and a mocked interpretation context
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);

        // Use a real ImplicitModel instance so we can inspect the side‑effect
        ImplicitModel model = new ImplicitModel();
        Mockito.when(ec.peekObject()).thenReturn(model);

        // Act: invoke the method under test
        String expectedBody = "sample body text";
        action.body(ec, expectedBody);

        // Assert: the model's body should have been set
        assertEquals("The body text should be stored in the ImplicitModel", expectedBody, model.getBody());

        // Verify that no error was reported to the context
        Mockito.verify(ec, Mockito.never())
               .addError(Mockito.anyString(), Mockito.any(ActionException.class));
    }
}
