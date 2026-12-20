package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code body} method of {@link BaseModelAction}.
 */
public class BaseModelAction_body_3_STest {

    @Test
    public void testBody() throws ActionException {
        // Arrange: a simple Model instance that will receive the body text
        Model model = new Model();

        // Mock the interpretation context so that peekObject() returns our model
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ec.peekObject()).thenReturn(model);

        // Use an anonymous concrete subclass of BaseModelAction (the class itself is abstract)
        BaseModelAction action = new BaseModelAction() {
            // No additional behaviour required for this test
        };

        // Act: invoke the method under test
        String bodyText = "sample body text";
        action.body(ec, bodyText);

        // Assert: the model should now contain the supplied body text
        assertEquals("The model's value must be set to the supplied body string",
                     bodyText, model.getValue());
    }
}
