package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Tests for {@link ImplicitModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class ImplicitModelAction_body_2_STest {

    @Test
    public void testBody() throws Exception {
        // Arrange: create the action and a mocked interpretation context
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);

        // Use a real ImplicitModel instance so we can inspect the side‑effect
        ImplicitModel model = new ImplicitModel();

        // The current Logback version does not expose a public peekObject() method.
        // Instead, the action obtains the current object from the object stack.
        // We therefore stub getObjectStack() to return a stack whose top element is our model.
        Stack<Object> stack = new Stack<>();
        stack.push(model);
        Mockito.when(ec.getObjectStack()).thenReturn(stack);

        // Act: invoke the method under test
        String expectedBody = "sample body text";
        action.body(ec, expectedBody);

        // Assert: the model's body should have been set.
        // The ImplicitModel class in the version used does not expose a public getter,
        // so we read the private field via reflection.
        Field bodyField = ImplicitModel.class.getDeclaredField("body");
        bodyField.setAccessible(true);
        String actualBody = (String) bodyField.get(model);
        assertEquals("The body text should be stored in the ImplicitModel", expectedBody, actualBody);

        // Verify that no error was reported to the context
        Mockito.verify(ec, Mockito.never())
               .addError(Mockito.anyString(), Mockito.any(ActionException.class));
    }
}
