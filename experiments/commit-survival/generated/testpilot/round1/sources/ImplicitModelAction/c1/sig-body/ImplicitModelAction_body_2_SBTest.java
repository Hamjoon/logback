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
 * Tests the {@code body} method of {@link ImplicitModelAction}.
 */
public class ImplicitModelAction_body_2_SBTest {

    @Test
    public void testBody() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the ImplicitModel that should receive the text
        ImplicitModel mockImplicitModel = Mockito.mock(ImplicitModel.class);

        // Prepare a stack containing the mock model – this mimics the internal state
        Stack<ImplicitModel> stack = new Stack<>();
        stack.push(mockImplicitModel);

        // Create the action under test
        ImplicitModelAction action = new ImplicitModelAction();

        // Inject the prepared stack into the private field `currentImplicitModelStack`
        Field stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        stackField.setAccessible(true);
        stackField.set(action, stack);

        // Mock the interpretation context (its behaviour is not needed for this test)
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);

        // The body text we want to add
        String bodyText = "sample body text";

        // Act ----------------------------------------------------------------
        action.body(ec, bodyText);

        // Assert -------------------------------------------------------------
        // Verify that the mock model received exactly one call to addText with the expected argument
        verify(mockImplicitModel, times(1)).addText(bodyText);
    }
}
