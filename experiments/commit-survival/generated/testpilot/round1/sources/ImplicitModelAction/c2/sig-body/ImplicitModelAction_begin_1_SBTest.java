package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;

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

        final String expectedTag = "myTag";
        final String expectedClassName = "com.example.MyClass";

        // The constant used by ImplicitModelAction for the class attribute is "class"
        when(attrs.getValue("class")).thenReturn(expectedClassName);

        // Act
        action.begin(ctx, expectedTag, attrs);

        // Assert
        // Capture the model that was pushed onto the interpretation context
        ArgumentCaptor<Model> modelCaptor = ArgumentCaptor.forClass(Model.class);
        verify(ctx, times(1)).pushModel(modelCaptor.capture());

        Model capturedModel = modelCaptor.getValue();
        assertNotNull("The pushed model should not be null", capturedModel);
        assertTrue("The pushed model should be an ImplicitModel", capturedModel instanceof ImplicitModel);

        ImplicitModel implicitModel = (ImplicitModel) capturedModel;
        assertThat(implicitModel.getTag(), is(expectedTag));
        assertThat(implicitModel.getClassName(), is(expectedClassName));
    }
}
