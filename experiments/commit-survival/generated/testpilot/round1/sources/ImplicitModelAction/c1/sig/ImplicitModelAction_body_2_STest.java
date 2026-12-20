package ch.qos.logback.core.joran.action;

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
        // Arrange: create a mock interpretation context that will return an ImplicitModel
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        ImplicitModel model = new ImplicitModel(); // concrete model provided by Logback
        Mockito.when(ec.peekObject()).thenReturn(model);

        // Act: invoke the method under test
        ImplicitModelAction action = new ImplicitModelAction();
        String expectedBody = "sample body text";
        action.body(ec, expectedBody);

        // Assert: the body should have been stored in the model
        assertEquals("The body text should be set on the ImplicitModel", expectedBody, model.getBody());

        // Verify that no error handling was triggered (the mock should not receive any addError calls)
        // The Action class records errors on its own logger, not on the context, so we only
        // verify that the context's peekObject was called exactly once.
        Mockito.verify(ec, Mockito.times(1)).peekObject();
    }
}
