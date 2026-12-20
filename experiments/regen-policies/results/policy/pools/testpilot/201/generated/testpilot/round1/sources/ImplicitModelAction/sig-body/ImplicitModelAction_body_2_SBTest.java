package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link ImplicitModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class ImplicitModelAction_body_2_SBTest {

    @Test
    public void testBody() throws Exception {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();

        // Create a mock ImplicitModel and push it onto a Stack
        ImplicitModel mockImplicitModel = Mockito.mock(ImplicitModel.class);
        Stack<ImplicitModel> stack = new Stack<>();
        stack.push(mockImplicitModel);

        // Use reflection to inject the stack into the private/protected field
        Field stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        stackField.setAccessible(true);
        stackField.set(action, stack);

        // Mock the interpretation context (not used by the method under test)
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);

        String bodyText = "sample body text";

        // Act
        action.body(mockEc, bodyText);

        // Assert
        // Verify that addText was called exactly once with the supplied body text
        verify(mockImplicitModel, times(1)).addText(bodyText);
    }
}
