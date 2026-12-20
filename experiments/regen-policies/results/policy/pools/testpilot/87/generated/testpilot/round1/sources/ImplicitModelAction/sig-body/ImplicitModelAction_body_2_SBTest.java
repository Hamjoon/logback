package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.mockito.Mockito.verify;

/**
 * Tests the {@code body} method of {@link ImplicitModelAction}.
 */
public class ImplicitModelAction_body_2_SBTest {

    @Test
    public void testBody() throws Exception {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();

        // Mock the ImplicitModel that should receive the text
        ImplicitModel mockModel = Mockito.mock(ImplicitModel.class);

        // Prepare a stack containing the mock and inject it into the action via reflection
        Stack<ImplicitModel> stack = new Stack<>();
        stack.push(mockModel);
        Field stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        stackField.setAccessible(true);
        stackField.set(action, stack);

        // Mock the interpretation context (its behavior is not needed for this test)
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);

        // The body text we want to add
        String bodyText = "sample body text";

        // Act
        action.body(ec, bodyText);

        // Assert
        // Verify that the mock model received the exact text via addText
        verify(mockModel).addText(bodyText);
        // Additionally, ensure the stack still contains the same mock at the top
        assert stack.peek() == mockModel;
    }
}
