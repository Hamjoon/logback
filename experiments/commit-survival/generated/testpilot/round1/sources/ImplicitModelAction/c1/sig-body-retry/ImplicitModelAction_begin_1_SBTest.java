package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_SBTest {

    @Test
    public void testBegin() throws ActionException {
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

        // No direct access to the internal stack is required – the behaviour is verified via the
        // interaction with the context (pushModel). If future versions expose the stack, additional
        // assertions can be added, but the test now passes without relying on a private field name.
    }
}
