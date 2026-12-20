package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_SBTest {

    @Test
    public void testBegin() throws ActionException, NoSuchFieldException, IllegalAccessException {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();

        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("class")).thenReturn("com.example.MyClass");

        // Act
        action.begin(ctx, "myTag", attrs);

        // Assert – verify that the context received the correct model
        ArgumentCaptor<Model> modelCaptor = ArgumentCaptor.forClass(Model.class);
        verify(ctx, times(1)).pushModel(modelCaptor.capture());

        Model capturedModel = modelCaptor.getValue();
        assertTrue("Captured model should be an ImplicitModel", capturedModel instanceof ImplicitModel);
        ImplicitModel implicitModel = (ImplicitModel) capturedModel;
        assertEquals("Tag name should be set", "myTag", implicitModel.getTag());
        assertEquals("Class name should be set", "com.example.MyClass", implicitModel.getClassName());

        // Assert – verify that the internal stack also contains the same model
        Field stackField = ImplicitModelAction.class.getDeclaredField("implicitModelStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<ImplicitModel> stack = (Stack<ImplicitModel>) stackField.get(action);
        assertFalse("Stack should not be empty after begin()", stack.isEmpty());
        ImplicitModel top = stack.peek();
        assertSame("The model on the stack should be the same instance pushed to the context",
                implicitModel, top);
    }
}
