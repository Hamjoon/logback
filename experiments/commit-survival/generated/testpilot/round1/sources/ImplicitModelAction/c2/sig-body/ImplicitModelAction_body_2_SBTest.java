package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ImplicitModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class ImplicitModelAction_body_2_SBTest {

    @Test
    public void testBody() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create the action under test
        ImplicitModelAction action = new ImplicitModelAction();

        // Mock the ImplicitModel that should receive the text
        ImplicitModel mockModel = mock(ImplicitModel.class);

        // Use reflection to inject a Stack containing the mock into the private field
        Field stackField = ImplicitModelAction.class.getDeclaredField("currentImplicitModelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) stackField.get(action);
        if (stack == null) {
            stack = new Stack<>();
        }
        stack.clear();
        stack.push(mockModel);
        stackField.set(action, stack);

        // Mock the SaxEventInterpretationContext (its behaviour is not used in body)
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);

        // Act ----------------------------------------------------------------
        String bodyText = "sample body text";
        action.body(ec, bodyText);

        // Assert -------------------------------------------------------------
        // Verify that the mock model received the exact text
        verify(mockModel, times(1)).addText(bodyText);

        // Ensure the stack still contains the same model (no side‑effects)
        assertEquals(1, stack.size());
        assertSame(mockModel, stack.peek());
    }
}
