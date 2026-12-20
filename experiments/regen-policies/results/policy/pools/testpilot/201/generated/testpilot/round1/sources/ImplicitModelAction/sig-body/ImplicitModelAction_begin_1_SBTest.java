package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ImplicitModelAction_begin_1_SBTest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();

        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);

        final String tagName = "myTag";
        final String className = "com.example.MyClass";

        // The constant used inside ImplicitModelAction for the class attribute is "class"
        when(attrs.getValue("class")).thenReturn(className);

        // Act
        action.begin(ctx, tagName, attrs);

        // Assert that the context received the model via pushModel(...)
        ArgumentCaptor<ImplicitModel> modelCaptor = ArgumentCaptor.forClass(ImplicitModel.class);
        verify(ctx, times(1)).pushModel(modelCaptor.capture());

        ImplicitModel capturedModel = modelCaptor.getValue();
        assertNotNull("The model pushed to the context must not be null", capturedModel);
        assertThat(capturedModel.getTag(), is(tagName));
        assertThat(capturedModel.getClassName(), is(className));

        // Also verify that the action's internal stack contains the same model
        // The implicitModelStack field is protected in ActionBase, so we can access it directly
        assertFalse("The internal implicit model stack should not be empty", action.implicitModelStack.isEmpty());
        ImplicitModel topModel = (ImplicitModel) action.implicitModelStack.peek();
        assertSame("The model on the internal stack must be the same instance pushed to the context",
                capturedModel, topModel);
    }
}
