package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_SBTest {

    @Test
    public void testBegin() throws ActionException, NoSuchFieldException, IllegalAccessException {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();

        // Mock the interpretation context – we only need to verify pushModel(...)
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);

        // Mock the Attributes to return a class name for the "class" attribute
        Attributes attrs = mock(Attributes.class);
        // The constant name used inside ImplicitModelAction is "class"
        when(attrs.getValue("class")).thenReturn("com.example.MyClass");

        String elementName = "myTag";

        // Act
        action.begin(ctx, elementName, attrs);

        // Assert that the context received the correct model
        ArgumentCaptor<Model> modelCaptor = ArgumentCaptor.forClass(Model.class);
        verify(ctx, times(1)).pushModel(modelCaptor.capture());

        Model pushedModel = modelCaptor.getValue();
        assertTrue("Pushed model should be an ImplicitModel", pushedModel instanceof ImplicitModel);
        ImplicitModel implicitModel = (ImplicitModel) pushedModel;
        assertEquals("Tag name should be set", elementName, implicitModel.getTag());
        assertEquals("Class name should be set", "com.example.MyClass", implicitModel.getClassName());

        // Verify that the action's internal stack also contains the same model.
        // The exact field name may differ between Logback versions, so we locate it
        // dynamically by searching for a Stack field.
        Field stackField = null;
        for (Field f : ImplicitModelAction.class.getDeclaredFields()) {
            if (Stack.class.isAssignableFrom(f.getType())) {
                stackField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal Stack field in ImplicitModelAction", stackField);
        stackField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Stack<ImplicitModel> internalStack = (Stack<ImplicitModel>) stackField.get(action);
        assertEquals("Internal stack should contain exactly one element", 1, internalStack.size());
        assertSame("The model on the internal stack should be the same instance pushed to the context",
                implicitModel, internalStack.peek());
    }
}
